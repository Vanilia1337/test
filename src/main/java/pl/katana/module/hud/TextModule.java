package pl.katana.module.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import pl.katana.module.HudModule;
import pl.katana.module.Theme;

import java.util.function.Function;

/** Prosty modul tekstowy: "LABEL wartosc" w ciemnym panelu z czerwonym paskiem. */
public class TextModule extends HudModule {
	private final String label;
	private final Function<MinecraftClient, String> value;

	public TextModule(String id, String name, String label, int x, int y, Function<MinecraftClient, String> value) {
		super(id, name, x, y);
		this.label = label;
		this.value = value;
	}

	@Override
	public int width(MinecraftClient c) {
		return 8 + c.textRenderer.getWidth(label + " " + value.apply(c));
	}

	@Override
	public int height(MinecraftClient c) { return 14; }

	@Override
	protected void renderContent(DrawContext ctx, MinecraftClient c) {
		int w = width(c), h = height(c);
		ctx.fill(0, 0, w, h, Theme.BG);
		ctx.fill(0, 0, 2, h, Theme.ACCENT);
		int lw = c.textRenderer.getWidth(label + " ");
		ctx.drawText(c.textRenderer, label, 6, 3, Theme.MUTED, false);
		ctx.drawText(c.textRenderer, value.apply(c), 6 + lw, 3, Theme.TEXT, false);
	}
}
