package pl.katana;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.katana.config.Config;
import pl.katana.cosmetics.CosmeticFeature;
import pl.katana.cosmetics.CosmeticManager;
import pl.katana.cosmetics.CosmeticModels;
import pl.katana.gui.MenuScreen;
import pl.katana.module.ModuleManager;
import pl.katana.module.Zoom;

public class KatanaClient implements ClientModInitializer {
	public static final String ID = "katana";
	public static final String NAME = "Katana";
	public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

	public static KeyBinding menuKey;
	public static KeyBinding zoomKey;

	@Override
	public void onInitializeClient() {
		Config.load();
		CosmeticManager.load();
		ModuleManager.init();
		CosmeticModels.registerLayers();

		menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.katana.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));
		zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.katana.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, KeyBinding.Category.MISC));

		// HUD
		HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS,
				Identifier.of(ID, "hud"), (ctx, tick) -> ModuleManager.render(ctx));

		// tick
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			ModuleManager.tick(client);
			Zoom.tick(client);
			while (menuKey.wasPressed()) {
				client.setScreen(new MenuScreen(client.currentScreen));
			}
		});

		// kosmetyki na graczu
		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			if (renderer instanceof PlayerEntityRenderer<?> player) {
				helper.register(new CosmeticFeature(player, context.getEntityModels()));
			}
		});

		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
			Zoom.reset(client);
			Config.save();
		});

		LOGGER.info("Katana Client zaladowany");
	}
}
