package pl.katana.cosmetics;

public enum Rarity {
	COMMON(0xAAAAAA), RARE(0x55AAFF), EPIC(0xC070FF), LEGENDARY(0xFFAA00);

	public final int color;

	Rarity(int color) { this.color = color; }
}
