package pl.katana.cosmetics;

public enum CosmeticType {
	WINGS("Wings"), HAT("Hats"), CAPE("Capes"), BACK("Back");

	public final String label;

	CosmeticType(String label) { this.label = label; }
}
