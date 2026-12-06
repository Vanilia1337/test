package pl.katana.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import pl.katana.config.Config;
import pl.katana.gui.HudEditorScreen;
import pl.katana.module.hud.*;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
	public static final List<HudModule> MODULES = new ArrayList<>();

	private ModuleManager() {}

	public static void init() {
		MODULES.add(new TextModule("fps", "FPS", "FPS", 6, 6, c -> String.valueOf(c.getCurrentFps())));
		MODULES.add(new TextModule("cps", "CPS", "CPS", 6, 24,
				c -> CpsCounter.left() + " | " + CpsCounter.right()));
		MODULES.add(new TextModule("coords", "Coordinates", "XYZ", 6, 42, c -> {
			if (c.player == null) return "-";
			return c.player.getBlockX() + " " + c.player.getBlockY() + " " + c.player.getBlockZ()
					+ "  " + c.player.getHorizontalFacing().asString().substring(0, 1).toUpperCase();
		}));
		MODULES.add(new TextModule("ping", "Ping", "PING", 6, 60, c -> {
			if (c.player == null || c.getNetworkHandler() == null) return "-";
			var e = c.getNetworkHandler().getPlayerListEntry(c.player.getUuid());
			return e == null ? "-" : e.getLatency() + "ms";
		}));
		MODULES.add(new KeystrokesModule(6, 90));
		MODULES.add(new ArmorModule(6, 158));

		// wczytaj zapisane ustawienia
		for (HudModule m : MODULES) {
			Config.ModuleCfg cfg = Config.data.modules.get(m.id);
			if (cfg != null) {
				m.enabled = cfg.enabled;
				m.x = cfg.x;
				m.y = cfg.y;
				m.scale = cfg.scale;
			}
		}
	}

	/** Przepisz stan modulow do configu (przed zapisem). */
	public static void capture() {
		for (HudModule m : MODULES) {
			Config.ModuleCfg cfg = new Config.ModuleCfg();
			cfg.enabled = m.enabled;
			cfg.x = m.x;
			cfg.y = m.y;
			cfg.scale = m.scale;
			Config.data.modules.put(m.id, cfg);
		}
	}

	public static void tick(MinecraftClient c) {
		CpsCounter.tick(c);
		for (HudModule m : MODULES) m.tick(c);
	}

	public static void render(DrawContext ctx) {
		MinecraftClient c = MinecraftClient.getInstance();
		if (c.options.hudHidden || c.player == null || c.currentScreen instanceof HudEditorScreen) return;
		for (HudModule m : MODULES) if (m.enabled) m.draw(ctx, c);
	}
}
