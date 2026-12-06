package pl.katana.module.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import pl.katana.module.HudModule;
import pl.katana.module.Theme;

public class KeystrokesModule extends HudModule {
	public KeystrokesModule(int x, int y) { super("keystrokes", "Keystrokes", x, y); }

	@Override public int width(MinecraftClient c) { return 62; }
	@Override public int height(MinecraftClient c) { return 62; }

	private void key(DrawContext ctx, MinecraftClient c, String label, KeyBinding kb, int x, int y, int w, int h) {
		boolean on = kb.isPressed();
		ctx.fill(x, y, x + w, y + h, on ? Theme.ACCENT : Theme.BG);
		Theme.border(ctx, x, y, w, h, on ? 0xFFFFFFFF : 0x55FFFFFF);
		Theme.centered(ctx, c.textRenderer, label, x + w / 2, y + (h - 8) / 2, Theme.TEXT);
	}

	@Override
	protected void renderContent(DrawContext ctx, MinecraftClient c) {
		var o = c.options;
		key(ctx, c, "W", o.forwardKey, 21, 0, 20, 20);
		key(ctx, c, "A", o.leftKey, 0, 21, 20, 20);
		key(ctx, c, "S", o.backKey, 21, 21, 20, 20);
		key(ctx, c, "D", o.rightKey, 42, 21, 20, 20);
		key(ctx, c, "LMB " + CpsCounter.left(), o.attackKey, 0, 42, 30, 9 + 11);
		key(ctx, c, "RMB " + CpsCounter.right(), o.useKey, 31, 42, 31, 9 + 11);
	}
}
