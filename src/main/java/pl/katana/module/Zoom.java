package pl.katana.module;

import net.minecraft.client.MinecraftClient;
import pl.katana.KatanaClient;

/** Zoom pod klawiszem (domyslnie C): chwilowo ustawia FOV na 30. */
public final class Zoom {
	private static Integer saved;

	private Zoom() {}

	public static void tick(MinecraftClient c) {
		var fov = c.options.getFov();
		boolean on = KatanaClient.zoomKey.isPressed() && c.currentScreen == null;
		if (on && saved == null) {
			saved = fov.getValue();
			fov.setValue(30);
		} else if (!on && saved != null) {
			fov.setValue(saved);
			saved = null;
		}
	}

	public static void reset(MinecraftClient c) {
		if (saved != null) {
			c.options.getFov().setValue(saved);
			saved = null;
		}
	}
}
