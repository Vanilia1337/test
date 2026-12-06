package pl.katana.cosmetics;

import net.minecraft.util.Identifier;
import pl.katana.KatanaClient;

/**
 * @param model nazwa ksztaltu z CosmeticModels (np. "wings", "kasa", "katana")
 * @param glow  true = renderuj pelna jasnoscia (swieci w ciemnosci)
 */
public record Cosmetic(String id, CosmeticType type, String name, Rarity rarity, String model, boolean glow) {
	public Identifier texture() {
		return Identifier.of(KatanaClient.ID, "textures/cosmetics/" + id + ".png");
	}
}
