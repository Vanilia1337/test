package pl.katana.gui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import pl.katana.config.Config;
import pl.katana.module.HudModule;
import pl.katana.module.ModuleManager;
import pl.katana.module.Theme;

/** Przeciagaj elementy HUD myszka, kolko = rozmiar. ESC zapisuje. */
public class HudEditorScreen extends Screen {
	private final Screen parent;
	private HudModule dragging;

	public HudEditorScreen(Screen parent) {
		super(Text.literal("HUD Editor"));
		this.parent = parent;
	}

	@Override
	public void render(DrawContext ctx, int mx, int my, float delta) {
		ctx.fill(0, 0, width, height, 0x66000000);
		for (HudModule m : ModuleManager.MODULES) {
			if (!m.enabled) continue;
			m.draw(ctx, client);
			boolean over = m == dragging || (dragging == null && m.hit(mx, my, client));
			Theme.border(ctx, m.x - 1, m.y - 1, m.scaledWidth(client) + 2, m.scaledHeight(client) + 2,
					over ? Theme.ACCENT : 0x55FFFFFF);
		}
		Theme.centered(ctx, textRenderer, "Przeciagaj elementy myszka  |  Kolko = rozmiar  |  ESC = zapisz",
				width / 2, 8, Theme.TEXT);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() == 0) {
			for (int i = ModuleManager.MODULES.size() - 1; i >= 0; i--) {
				HudModule m = ModuleManager.MODULES.get(i);
				if (m.enabled && m.hit(click.x(), click.y(), client)) {
					dragging = m;
					return true;
				}
			}
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseDragged(Click click, double dx, double dy) {
		if (dragging != null) {
			dragging.x = (int) Math.max(0, Math.min(width - dragging.scaledWidth(client), dragging.x + dx));
			dragging.y = (int) Math.max(0, Math.min(height - dragging.scaledHeight(client), dragging.y + dy));
			return true;
		}
		return super.mouseDragged(click, dx, dy);
	}

	@Override
	public boolean mouseReleased(Click click) {
		dragging = null;
		return super.mouseReleased(click);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double h, double v) {
		for (HudModule m : ModuleManager.MODULES) {
			if (m.enabled && m.hit(mx, my, client)) {
				m.scale = Math.max(0.5f, Math.min(3f, m.scale + (float) v * 0.1f));
				return true;
			}
		}
		return super.mouseScrolled(mx, my, h, v);
	}

	@Override
	public void removed() { Config.save(); }

	@Override
	public void close() { client.setScreen(parent); }
}
