package pl.katana.cosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.EntityModelLoader;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;

/** Warstwa dokladana do renderera gracza - rysuje zalozone kosmetyki. */
public class CosmeticFeature extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {

	public CosmeticFeature(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context, EntityModelLoader loader) {
		super(context);
		CosmeticModels.bake(loader);
	}

	@Override
	public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
					   PlayerEntityRenderState state, float limbAngle, float limbDistance) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null || state.invisible || state.playerName == null) return;
		// Na razie tylko lokalny gracz (inni potrzebuja backendu - patrz README)
		if (!state.playerName.getString().equals(mc.player.getName().getString())) return;

		PlayerEntityModel model = getContextModel();
		for (Cosmetic c : CosmeticManager.equippedLocal()) {
			CosmeticModels.render(c, model, matrices, queue, light, state, limbDistance);
		}
	}
}
