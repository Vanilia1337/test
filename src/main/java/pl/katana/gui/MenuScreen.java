package pl.katana.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import pl.katana.config.Config;
import pl.katana.module.HudModule;
import pl.katana.module.ModuleManager;
import pl.katana.module.Theme;

/** Glowne menu klienta (RIGHT SHIFT): wlaczanie modulow HUD, edytor HUD, kosmetyki. */
public class MenuScreen extends Screen {
	private final Screen parent;

	public MenuScreen(Screen parent) {
		super(Text.literal("Katana Client"));
		this.parent = parent;
	}

	private static Text label(HudModule m) {
		return Text.literal(m.name + ": " + (m.enabled ? "ON" : "OFF"));
	}

	@Override
	protected void init() {
		int colW = 150, x0 = width / 2 - colW - 4, y0 = 44;
		int i = 0;
		for (HudModule m : ModuleManager.MODULES) {
			int x = x0 + (i % 2) * (colW + 8);
			int y = y0 + (i / 2) * 24;
			addDrawableChild(ButtonWidget.builder(label(m), b -> {
				m.enabled = !m.enabled;
				b.setMessage(label(m));
			}).dimensions(x, y, colW, 20).build());
			i++;
		}
		int by = y0 + ((i + 1) / 2) * 24 + 12;
		addDrawableChild(ButtonWidget.builder(Text.literal("HUD Editor"),
				b -> client.setScreen(new HudEditorScreen(this))).dimensions(x0, by, colW, 20).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("Cosmetics"),
				b -> client.setScreen(new CosmeticsScreen(this))).dimensions(x0 + colW + 8, by, colW, 20).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("Done"),
				b -> close()).dimensions(width / 2 - 75, by + 28, 150, 20).build());
	}

	@Override
	public void render(DrawContext ctx, int mx, int my, float delta) {
		super.render(ctx, mx, my, delta);
		Theme.centered(ctx, textRenderer, "KATANA CLIENT", width / 2, 18, Theme.TEXT);
		ctx.fill(width / 2 - 40, 30, width / 2 + 40, 31, Theme.ACCENT);
	}

	@Override
	public void removed() { Config.save(); }

	@Override
	public void close() { client.setScreen(parent); }
}
