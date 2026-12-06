package pl.katana.module;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** Kolory i male helpery rysowania: czern, biel, czerwony akcent. */
public final class Theme {
	public static final int ACCENT = 0xFFE0102B;
	public static final int BG = 0x99000000;
	public static final int BG_DARK = 0xCC000000;
	public static final int TEXT = 0xFFFFFFFF;
	public static final int MUTED = 0xFFB0B0B0;

	private Theme() {}

	public static void border(DrawContext ctx, int x, int y, int w, int h, int color) {
		ctx.fill(x, y, x + w, y + 1, color);
		ctx.fill(x, y + h - 1, x + w, y + h, color);
		ctx.fill(x, y, x + 1, y + h, color);
		ctx.fill(x + w - 1, y, x + w, y + h, color);
	}

	public static void centered(DrawContext ctx, TextRenderer tr, String text, int cx, int y, int color) {
		ctx.drawText(tr, text, cx - tr.getWidth(text) / 2, y, color, true);
	}

	public static int alpha(int argb, float a) {
		int na = Math.max(0, Math.min(255, (int) (((argb >>> 24) & 0xFF) * a)));
		return (na << 24) | (argb & 0xFFFFFF);
	}
}
