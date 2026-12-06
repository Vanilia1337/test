package pl.katana.cosmetics;

import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.model.*;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Quaternionf;
import pl.katana.KatanaClient;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Ksztalty 3D kosmetykow zbudowane w kodzie (kostki, jak w Blockbench).
 * Jeden ksztalt moze miec wiele tekstur (np. "wings" -> angel/raven/demon...).
 *
 * Uklad wspolrzednych: jednostki = piksele modelu, Y rosnie W DOL, przod gracza to -Z, tyl to +Z.
 *  - HEAD: poczatek ukladu = srodek podstawy glowy (czubek glowy to y = -8)
 *  - BODY: poczatek ukladu = srodek gory tulowia (tulow: y 0..12, z -2..2)
 */
public final class CosmeticModels {
	public enum Anchor { HEAD, BODY }

	private record Shape(Anchor anchor, Supplier<TexturedModelData> data) {}

	private static final Map<String, Shape> SHAPES = new LinkedHashMap<>();
	private static final Map<String, EntityModelLayer> LAYERS = new HashMap<>();
	private static final Map<String, ModelPart> BAKED = new HashMap<>();

	static {
		SHAPES.put("wings", new Shape(Anchor.BODY, CosmeticModels::wings));
		SHAPES.put("cape", new Shape(Anchor.BODY, CosmeticModels::cape));
		SHAPES.put("katana", new Shape(Anchor.BODY, CosmeticModels::katana));
		SHAPES.put("backpack", new Shape(Anchor.BODY, CosmeticModels::backpack));
		SHAPES.put("quiver", new Shape(Anchor.BODY, CosmeticModels::quiver));
		SHAPES.put("kasa", new Shape(Anchor.HEAD, CosmeticModels::kasa));
		SHAPES.put("horns", new Shape(Anchor.HEAD, CosmeticModels::horns));
		SHAPES.put("ears", new Shape(Anchor.HEAD, CosmeticModels::ears));
		SHAPES.put("halo", new Shape(Anchor.HEAD, CosmeticModels::halo));
		SHAPES.put("crown", new Shape(Anchor.HEAD, CosmeticModels::crown));
		SHAPES.put("tophat", new Shape(Anchor.HEAD, CosmeticModels::tophat));
	}

	private CosmeticModels() {}

	// ------------------------------------------------------------------ rejestracja / bake

	public static void registerLayers() {
		SHAPES.forEach((id, shape) -> {
			EntityModelLayer layer = new EntityModelLayer(Identifier.of(KatanaClient.ID, id), "main");
			LAYERS.put(id, layer);
			EntityModelLayerRegistry.registerModelLayer(layer, () -> shape.data().get());
		});
	}

	public static void bake(EntityModelLoader loader) {
		LAYERS.forEach((id, layer) -> BAKED.put(id, loader.getModelPart(layer)));
	}

	// ------------------------------------------------------------------ render

	public static void render(Cosmetic c, PlayerEntityModel model, MatrixStack m, OrderedRenderCommandQueue queue,
							  int light, PlayerEntityRenderState state, float limbDistance) {
		Shape shape = SHAPES.get(c.model());
		ModelPart root = BAKED.get(c.model());
		if (shape == null || root == null) return;

		animate(c.model(), root, state.age, limbDistance);

		m.push();
		apply(m, shape.anchor() == Anchor.HEAD ? model.head : model.body);
		RenderLayer layer = RenderLayer.getEntityCutoutNoCull(c.texture());
		int l = c.glow() ? 0xF000F0 : light;
		queue.submitModelPart(root, m, layer, l, OverlayTexture.DEFAULT_UV, null);
		m.pop();
	}

	/** Przenosi macierz do ukladu danej czesci ciala (pivot + obrot), tak jak robi to ModelPart. */
	private static void apply(MatrixStack m, ModelPart p) {
		m.translate(p.originX / 16f, p.originY / 16f, p.originZ / 16f);
		if (p.pitch != 0 || p.yaw != 0 || p.roll != 0) {
			m.multiply(new Quaternionf().rotationZYX(p.roll, p.yaw, p.pitch));
		}
	}

	private static void animate(String model, ModelPart root, float age, float limb) {
		switch (model) {
			case "wings" -> {
				float flap = (float) Math.sin(age * 0.12f) * 0.10f + limb * 0.25f;
				root.getChild("left").yaw = -(0.55f + flap);
				root.getChild("right").yaw = 0.55f + flap;
			}
			case "cape" -> root.getChild("cape").pitch = 0.10f + limb * 0.55f + (float) Math.sin(age * 0.08f) * 0.03f;
			case "halo" -> root.getChild("ring").originY = -12f + (float) Math.sin(age * 0.1f) * 0.6f;
			default -> {}
		}
	}

	// ------------------------------------------------------------------ helpery budowy

	private static ModelPartBuilder b() { return ModelPartBuilder.create(); }

	private static ModelPartData part(ModelPartData root, String name, ModelPartBuilder builder,
									  float x, float y, float z, float pitch, float yaw, float roll) {
		return root.addChild(name, builder, ModelTransform.of(x, y, z, pitch, yaw, roll));
	}

	private static ModelPartData part(ModelPartData root, String name, ModelPartBuilder builder, float x, float y, float z) {
		return part(root, name, builder, x, y, z, 0, 0, 0);
	}

	// ------------------------------------------------------------------ BODY

	// Skrzydla: tekstura 64x64, tylna sciana na (22,1) 20x24, przednia lustrzana na (1,1)
	private static TexturedModelData wings() {
		ModelData d = new ModelData();
		ModelPartData r = d.getRoot();
		part(r, "left", b().uv(0, 0).cuboid(0, -4, 0, 20, 24, 1), 1, 2, 2.5f);
		part(r, "right", b().uv(0, 0).mirrored().cuboid(-20, -4, 0, 20, 24, 1), -1, 2, 2.5f);
		return TexturedModelData.of(d, 64, 64);
	}

	// Peleryna: tekstura 64x32, tak jak w vanilli (10x16x1 od (0,0))
	private static TexturedModelData cape() {
		ModelData d = new ModelData();
		part(d.getRoot(), "cape", b().uv(0, 0).cuboid(-5, 0, 0, 10, 16, 1), 0, 0, 2.2f);
		return TexturedModelData.of(d, 64, 32);
	}

	private static TexturedModelData katana() {
		ModelData d = new ModelData();
		part(d.getRoot(), "k", b()
				.uv(0, 0).cuboid(-0.5f, -9, -0.5f, 1, 20, 1)      // rekojesc + saya
				.uv(8, 0).cuboid(-1.5f, -3, -1.5f, 3, 1, 3),      // tsuba
				0, 6, 2.8f, 0, 0, 0.55f);
		return TexturedModelData.of(d, 64, 64);
	}

	private static TexturedModelData backpack() {
		ModelData d = new ModelData();
		part(d.getRoot(), "bag", b()
				.uv(0, 0).cuboid(-4, 0, 0, 8, 10, 4)
				.uv(0, 16).cuboid(-3, 6, 4, 6, 3, 1),
				0, 1, 2);
		return TexturedModelData.of(d, 64, 64);
	}

	private static TexturedModelData quiver() {
		ModelData d = new ModelData();
		part(d.getRoot(), "q", b()
				.uv(0, 0).cuboid(-1.5f, -5, -1.5f, 3, 10, 3)
				.uv(0, 16).cuboid(-1, -8, -0.5f, 1, 3, 1)
				.uv(0, 16).cuboid(0.3f, -8.6f, 0.4f, 1, 3, 1),
				0, 6, 2.8f, 0, 0, -0.45f);
		return TexturedModelData.of(d, 64, 64);
	}

	// ------------------------------------------------------------------ HEAD

	private static TexturedModelData kasa() {
		ModelData d = new ModelData();
		part(d.getRoot(), "kasa", b()
				.uv(0, 0).cuboid(-7, -1, -7, 14, 1, 14)
				.uv(0, 0).cuboid(-5.5f, -2, -5.5f, 11, 1, 11)
				.uv(0, 0).cuboid(-4, -3, -4, 8, 1, 8)
				.uv(0, 0).cuboid(-2.5f, -4, -2.5f, 5, 1, 5)
				.uv(0, 0).cuboid(-1, -5, -1, 2, 1, 2),
				0, -8, 0);
		return TexturedModelData.of(d, 64, 64);
	}

	private static TexturedModelData horns() {
		ModelData d = new ModelData();
		ModelPartData r = d.getRoot();
		part(r, "l1", b().uv(0, 0).cuboid(-1, -3, -1, 2, 3, 2), 3, -8, -1, 0, 0, 0.35f);
		part(r, "l2", b().uv(0, 8).cuboid(-0.5f, -3, -0.5f, 1, 3, 1), 4.0f, -10.8f, -1, 0, 0, 0.8f);
		part(r, "r1", b().uv(0, 0).cuboid(-1, -3, -1, 2, 3, 2), -3, -8, -1, 0, 0, -0.35f);
		part(r, "r2", b().uv(0, 8).cuboid(-0.5f, -3, -0.5f, 1, 3, 1), -4.0f, -10.8f, -1, 0, 0, -0.8f);
		return TexturedModelData.of(d, 64, 64);
	}

	private static TexturedModelData ears() {
		ModelData d = new ModelData();
		ModelPartData r = d.getRoot();
		part(r, "l1", b().uv(0, 0).cuboid(-1.5f, -3, -0.5f, 3, 3, 1), 2.5f, -8, -1, 0, 0, 0.15f);
		part(r, "l2", b().uv(0, 8).cuboid(-1, -2, -0.5f, 2, 2, 1), 2.95f, -10.97f, -1, 0, 0, 0.15f);
		part(r, "r1", b().uv(0, 0).cuboid(-1.5f, -3, -0.5f, 3, 3, 1), -2.5f, -8, -1, 0, 0, -0.15f);
		part(r, "r2", b().uv(0, 8).cuboid(-1, -2, -0.5f, 2, 2, 1), -2.95f, -10.97f, -1, 0, 0, -0.15f);
		return TexturedModelData.of(d, 64, 64);
	}

	private static TexturedModelData halo() {
		ModelData d = new ModelData();
		part(d.getRoot(), "ring", b()
				.uv(0, 0).cuboid(-5, 0, -5, 10, 1, 1)
				.uv(0, 0).cuboid(-5, 0, 4, 10, 1, 1)
				.uv(0, 0).cuboid(-5, 0, -4, 1, 1, 8)
				.uv(0, 0).cuboid(4, 0, -4, 1, 1, 8),
				0, -12, 0);
		return TexturedModelData.of(d, 64, 64);
	}

	private static TexturedModelData crown() {
		ModelData d = new ModelData();
		part(d.getRoot(), "crown", b()
				.uv(0, 0).cuboid(-4.5f, -2, -4.5f, 9, 2, 1)
				.uv(0, 0).cuboid(-4.5f, -2, 3.5f, 9, 2, 1)
				.uv(0, 0).cuboid(-4.5f, -2, -3.5f, 1, 2, 7)
				.uv(0, 0).cuboid(3.5f, -2, -3.5f, 1, 2, 7)
				.uv(0, 0).cuboid(-4.5f, -4, -4.5f, 1, 2, 1)
				.uv(0, 0).cuboid(3.5f, -4, -4.5f, 1, 2, 1)
				.uv(0, 0).cuboid(-4.5f, -4, 3.5f, 1, 2, 1)
				.uv(0, 0).cuboid(3.5f, -4, 3.5f, 1, 2, 1)
				.uv(0, 0).cuboid(-0.5f, -4, -4.5f, 1, 2, 1)
				.uv(0, 0).cuboid(-0.5f, -4, 3.5f, 1, 2, 1),
				0, -8, 0);
		return TexturedModelData.of(d, 64, 64);
	}

	private static TexturedModelData tophat() {
		ModelData d = new ModelData();
		part(d.getRoot(), "hat", b()
				.uv(0, 0).cuboid(-6, -1, -6, 12, 1, 12)
				.uv(0, 16).cuboid(-4, -8, -4, 8, 7, 8)
				.uv(0, 34).cuboid(-4, -3, -4, 8, 2, 8, new Dilation(0.25f)),
				0, -8, 0);
		return TexturedModelData.of(d, 64, 64);
	}
}
