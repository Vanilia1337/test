package pl.katana.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import pl.katana.config.Config;
import pl.katana.cosmetics.Cosmetic;
import pl.katana.cosmetics.CosmeticManager;
import pl.katana.cosmetics.CosmeticType;
import pl.katana.module.Theme;

/** Zakladki: Wings / Hats / Capes / Back. Klik = zaloz / zdejmij. Podglad postaci po lewej (w swiecie). */
public class CosmeticsScreen extends Screen {
	private static CosmeticType tab = CosmeticType.WINGS;
	private final Screen parent;

	public CosmeticsScreen(Screen parent) {
		super(Text.literal("Cosmetics"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int px = width / 2, pw = Math.min(240, width - px - 20);
		CosmeticType[] types = CosmeticType.values();
		int tw = pw / types.length;
		for (int i = 0; i < types.length; i++) {
			CosmeticType t = types[i];
			addDrawableChild(ButtonWidget.builder(Text.literal((t == tab ? "> " : "") + t.label),
					b -> { tab = t; clearAndInit(); }).dimensions(px + i * tw, 34, tw - 2, 20).build());
		}
		int y = 62;
		for (Cosmetic c : CosmeticManager.ofType(tab)) {
			boolean on = CosmeticManager.isEquipped(c);
			Text name = Text.literal((on ? "[x] " : "[ ] ") + c.name())
					.setStyle(Style.EMPTY.withColor(c.rarity().color));
			addDrawableChild(ButtonWidget.builder(name, b -> {
				CosmeticManager.toggle(c);
				clearAndInit();
			}).dimensions(px, y, pw, 20).build());
			y += 23;
		}
		addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close())
				.dimensions(width / 2 - 50, height - 28, 100, 20).build());
	}

	@Override
	public void render(DrawContext ctx, int mx, int my, float delta) {
		super.render(ctx, mx, my, delta);
		Theme.centered(ctx, textRenderer, "COSMETICS", width / 2, 12, Theme.TEXT);
		ctx.fill(width / 2 - 30, 24, width / 2 + 30, 25, Theme.ACCENT);

		int x1 = 20, x2 = width / 2 - 20, y1 = 34, y2 = height - 40;
		ctx.fill(x1, y1, x2, y2, 0x66000000);
		Theme.border(ctx, x1, y1, x2 - x1, y2 - y1, 0x33FFFFFF);
		if (client.player != null) {
			int size = Math.max(20, (y2 - y1) / 2 - 10);
			InventoryScreen.drawEntity(ctx, x1, y1, x2, y2, size, 0.0625f, mx, my, client.player);
		} else {
			Theme.centered(ctx, textRenderer, "Wejdz do swiata, zeby zobaczyc podglad", (x1 + x2) / 2, (y1 + y2) / 2, Theme.MUTED);
		}
	}

	@Override
	public void removed() { Config.save(); }

	@Override
	public void close() { client.setScreen(parent); }
}
