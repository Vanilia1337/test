package pl.katana.module.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import pl.katana.module.HudModule;
import pl.katana.module.Theme;

public class ArmorModule extends HudModule {
	private static final EquipmentSlot[] SLOTS = {
			EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};

	public ArmorModule(int x, int y) { super("armor", "Armor", x, y); }

	@Override public int width(MinecraftClient c) { return 58; }
	@Override public int height(MinecraftClient c) { return SLOTS.length * 18 + 2; }

	@Override
	protected void renderContent(DrawContext ctx, MinecraftClient c) {
		if (c.player == null) return;
		ctx.fill(0, 0, width(c), height(c), Theme.BG);
		ctx.fill(0, 0, 2, height(c), Theme.ACCENT);
		int y = 2;
		for (EquipmentSlot slot : SLOTS) {
			ItemStack s = c.player.getEquippedStack(slot);
			if (!s.isEmpty()) {
				ctx.drawItem(s, 5, y);
				if (s.isDamageable()) {
					int left = s.getMaxDamage() - s.getDamage();
					int col = left * 4 < s.getMaxDamage() ? 0xFFFF5555 : Theme.TEXT;
					ctx.drawText(c.textRenderer, String.valueOf(left), 24, y + 4, col, false);
				}
			}
			y += 18;
		}
	}
}
