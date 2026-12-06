package pl.katana.gui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.render.RenderPipelines;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import pl.katana.KatanaClient;
import pl.katana.module.Theme;

import java.util.ArrayList;
import java.util.List;

/**
 * Ekran tytulowy: animowane tlo (klatki z GIF-a), fade-in z czerni,
 * panel z przyciskami po prawej, czerwony akcent.
 * Klatki: assets/katana/textures/gui/title/frame_000.png ... (generuje tools/gen_assets.py)
 */
public class KatanaTitleScreen extends Screen {
	// Jesli zmienisz GIF: uruchom tools/gen_assets.py i wpisz tu wypisane wartosci
	private static final int FRAME_COUNT = 19;
	private static final int FPS = 10;
	private static final int TEX_W = 854, TEX_H = 480;
	private static final Identifier[] FRAMES = new Identifier[FRAME_COUNT];

	static {
		for (int i = 0; i < FRAME_COUNT; i++) {
			FRAMES[i] = Identifier.of(KatanaClient.ID, String.format("textures/gui/title/frame_%03d.png", i));
		}
	}

	private static final class Btn {
		final String label;
		final Runnable action;
		int x, y, w, h;
		float hover;

		Btn(String label, Runnable action) {
			this.label = label;
			this.action = action;
		}

		boolean hit(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
	}

	private final List<Btn> buttons = new ArrayList<>();
	private long start;

	public KatanaTitleScreen() {
		super(Text.literal("Katana"));
	}

	@Override
	protected void init() {
		if (start == 0) start = System.currentTimeMillis();
		buttons.clear();
		buttons.add(new Btn("SINGLEPLAYER", () -> client.setScreen(new SelectWorldScreen(this))));
		buttons.add(new Btn("MULTIPLAYER", () -> client.setScreen(new MultiplayerScreen(this))));
		buttons.add(new Btn("COSMETICS", () -> client.setScreen(new CosmeticsScreen(this))));
		buttons.add(new Btn("KATANA SETTINGS", () -> client.setScreen(new MenuScreen(this))));
		buttons.add(new Btn("MINECRAFT OPTIONS", () -> client.setScreen(new OptionsScreen(this, client.options))));
		buttons.add(new Btn("QUIT", () -> client.scheduleStop()));

		int panelW = 230;
		int bw = 170, bh = 22, gap = 6;
		int total = buttons.size() * (bh + gap) - gap;
		int bx = width - panelW + (panelW - bw) / 2;
		int by = height / 2 - total / 2 + 24;
		for (int i = 0; i < buttons.size(); i++) {
			Btn b = buttons.get(i);
			b.x = bx;
			b.y = by + i * (bh + gap);
			b.w = bw;
			b.h = bh;
		}
	}

	@Override
	public void render(DrawContext ctx, int mx, int my, float delta) {
		long elapsed = System.currentTimeMillis() - start;

		// tlo: klatka GIF-a, skalowana "cover"
		int idx = (int) ((elapsed * FPS / 1000) % FRAME_COUNT);
		float s = Math.max(width / (float) TEX_W, height / (float) TEX_H);
		int dw = Math.round(TEX_W * s), dh = Math.round(TEX_H * s);
		ctx.drawTexture(RenderPipelines.GUI_TEXTURED, FRAMES[idx],
				(width - dw) / 2, (height - dh) / 2, 0f, 0f, dw, dh, TEX_W, TEX_H, TEX_W, TEX_H);
		ctx.fill(0, 0, width, height, 0x44000000);

		// panel po prawej
		int panelW = 230;
		ctx.fill(width - panelW, 0, width, height, 0xB0000000);
		ctx.fill(width - panelW, 0, width - panelW + 1, height, Theme.ACCENT);

		// logo
		var m = ctx.getMatrices();
		m.pushMatrix();
		m.translate(width - panelW / 2f, height / 2f - 112f);
		m.scale(3f, 3f);
		String logo = "KATANA";
		ctx.drawText(textRenderer, logo, -textRenderer.getWidth(logo) / 2, 0, Theme.TEXT, true);
		m.popMatrix();
		ctx.fill(width - panelW / 2 - 40, height / 2 - 82, width - panelW / 2 + 40, height / 2 - 81, Theme.ACCENT);
		Theme.centered(ctx, textRenderer, "C L I E N T", width - panelW / 2, height / 2 - 76, Theme.MUTED);

		// przyciski
		for (Btn b : buttons) {
			boolean over = b.hit(mx, my);
			b.hover += ((over ? 1f : 0f) - b.hover) * 0.25f;
			ctx.fill(b.x, b.y, b.x + b.w, b.y + b.h, Theme.alpha(0xFFFFFFFF, 0.04f + 0.12f * b.hover));
			ctx.fill(b.x, b.y, b.x + 2 + Math.round(3 * b.hover), b.y + b.h, Theme.ACCENT);
			Theme.border(ctx, b.x, b.y, b.w, b.h, Theme.alpha(0xFFFFFFFF, 0.25f + 0.5f * b.hover));
			int tx = b.x + 12 + Math.round(4 * b.hover);
			ctx.drawText(textRenderer, b.label, tx, b.y + (b.h - 8) / 2, over ? Theme.TEXT : Theme.MUTED, false);
		}

		ctx.drawText(textRenderer, "Katana Client 1.0.0  |  Minecraft 1.21.11", 6, height - 12, 0xFF808080, false);

		// fade-in z czerni (~1.2 s)
		float a = 1f - Math.min(1f, elapsed / 1200f);
		if (a > 0f) ctx.fill(0, 0, width, height, ((int) (a * 255) << 24));
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() == 0) {
			for (Btn b : buttons) {
				if (b.hit(click.x(), click.y())) {
					client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0f));
					b.action.run();
					return true;
				}
			}
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean shouldCloseOnEsc() { return false; }
}
