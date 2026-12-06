package pl.katana.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public abstract class HudModule {
	public final String id;
	public final String name;
	public boolean enabled = true;
	public int x, y;
	public float scale = 1f;

	protected HudModule(String id, String name, int x, int y) {
		this.id = id;
		this.name = name;
		this.x = x;
		this.y = y;
	}

	public abstract int width(MinecraftClient c);
	public abstract int height(MinecraftClient c);
	protected abstract void renderContent(DrawContext ctx, MinecraftClient c);

	public void tick(MinecraftClient c) {}

	public final void draw(DrawContext ctx, MinecraftClient c) {
		var m = ctx.getMatrices();
		m.pushMatrix();
		m.translate((float) x, (float) y);
		m.scale(scale, scale);
		renderContent(ctx, c);
		m.popMatrix();
	}

	public int scaledWidth(MinecraftClient c) { return Math.round(width(c) * scale); }
	public int scaledHeight(MinecraftClient c) { return Math.round(height(c) * scale); }

	public boolean hit(double mx, double my, MinecraftClient c) {
		return mx >= x && mx <= x + scaledWidth(c) && my >= y && my <= y + scaledHeight(c);
	}
}
