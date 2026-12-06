package pl.katana.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import pl.katana.gui.KatanaTitleScreen;

/** Podmienia oryginalny ekran tytulowy na nasz. */
@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
	@ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
	private Screen katana$replaceTitle(Screen screen) {
		return screen instanceof TitleScreen ? new KatanaTitleScreen() : screen;
	}
}
