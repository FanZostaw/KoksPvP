package pl.koks.pvp;

import java.util.ArrayDeque;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class Hud {
	/** Elementy, które można przeciągać. Pozycja domyślna w procentach ekranu. */
	enum Element {
		TARGET("TargetHUD", 130, 40, 55, 60),
		ARMOR("Zbroja", 56, 72, 1, 40),
		ITEMS("Przedmioty", 96, 18, 80, 90),
		INFO("Info", 130, 34, 1, 2);

		final String title;
		final int w, h, px, py;

		Element(String title, int w, int h, int px, int py) {
			this.title = title;
			this.w = w;
			this.h = h;
			this.px = px;
			this.py = py;
		}

		int x(int screenW) {
			return Math.max(0, Math.min(screenW - w, Config.get(name() + ".x", px * screenW / 100)));
		}

		int y(int screenH) {
			return Math.max(0, Math.min(screenH - h, Config.get(name() + ".y", py * screenH / 100)));
		}
	}

	private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
	private static boolean wasDown;

	static void tick(Minecraft mc) {
		boolean down = mc.options.keyAttack.isDown();
		if (down && !wasDown) CLICKS.add(System.currentTimeMillis());
		wasDown = down;
		while (!CLICKS.isEmpty() && System.currentTimeMillis() - CLICKS.peek() > 1000) CLICKS.poll();
	}

	static void draw(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.level == null) return;
		int w = g.guiWidth();
		int h = g.guiHeight();

		long since = System.currentTimeMillis() - HitEffects.hitTime;
		if (Config.on(Feature.HITMARKER) && since < 300) {
			int color = HitEffects.crit ? Ui.GOLD : Ui.TEXT;
			int cx = w / 2;
			int cy = h / 2;
			for (int i = 4; i < 8; i++) {
				g.fill(cx - i, cy - i, cx - i + 1, cy - i + 1, color);
				g.fill(cx + i, cy - i, cx + i + 1, cy - i + 1, color);
				g.fill(cx - i, cy + i, cx - i + 1, cy + i + 1, color);
				g.fill(cx + i, cy + i, cx + i + 1, cy + i + 1, color);
			}
			if (HitEffects.crit) g.centeredText(mc.font, "KRYT!", cx, cy - 20, Ui.GOLD);
		}

		LivingEntity t = HitEffects.target;
		// Karta tylko dla celu w zasięgu wzroku, żeby nie zdradzała pozycji zza ściany.
		if (Config.on(Feature.TARGET_HUD) && t != null && since < 4000 && t.isAlive() && !t.isInvisible()
				&& player.hasLineOfSight(t)) {
			Element e = Element.TARGET;
			int x = e.x(w);
			int y = e.y(h);
			Ui.round(g, x, y, e.w, e.h, 8, Ui.PANEL);
			g.text(mc.font, t.getName().getString(), x + 8, y + 6, Ui.TEXT, true);
			float hp = t.getHealth() + t.getAbsorptionAmount();
			float part = Math.max(0, Math.min(1, t.getHealth() / t.getMaxHealth()));
			g.text(mc.font, String.format("%.1f HP", hp), x + 8, y + 18, Ui.MUTED, true);
			Ui.round(g, x + 8, y + 30, e.w - 16, 5, 2, Ui.CARD);
			Ui.round(g, x + 8, y + 30, (int) ((e.w - 16) * part), 5, 2, part > 0.5F ? Ui.GREEN : part > 0.25F ? Ui.GOLD : Ui.RED);
		}

		EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
		boolean low = false;
		for (int i = 0; i < slots.length; i++) {
			ItemStack stack = player.getItemBySlot(slots[i]);
			if (stack.isEmpty() || !stack.isDamageableItem()) continue;
			int percent = 100 * (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage();
			low |= percent < 15;
			if (Config.on(Feature.ARMOR)) {
				int x = Element.ARMOR.x(w);
				int y = Element.ARMOR.y(h) + i * 18;
				g.item(stack, x, y);
				g.text(mc.font, percent + "%", x + 20, y + 4, percent < 15 ? Ui.RED : Ui.TEXT, true);
			}
		}
		if (low && Config.on(Feature.ARMOR_WARN)) {
			g.centeredText(mc.font, "Uwaga: zbroja zaraz pęknie!", w / 2, h / 2 + 24, Ui.RED);
		}

		if (Config.on(Feature.ITEMS)) {
			Item[] items = {Items.TOTEM_OF_UNDYING, Items.GOLDEN_APPLE, Items.ENDER_PEARL, Items.ARROW};
			int x = Element.ITEMS.x(w);
			int y = Element.ITEMS.y(h);
			for (int i = 0; i < items.length; i++) {
				int count = 0;
				for (int s = 0; s < player.getInventory().getContainerSize(); s++) {
					ItemStack stack = player.getInventory().getItem(s);
					if (stack.is(items[i])) count += stack.getCount();
				}
				g.item(new ItemStack(items[i]), x + i * 24, y);
				g.text(mc.font, String.valueOf(count), x + i * 24 + 10, y + 10, count == 0 ? Ui.MUTED : Ui.TEXT, true);
			}
		}

		if (Config.on(Feature.INFO)) {
			int x = Element.INFO.x(w);
			int y = Element.INFO.y(h);
			PlayerInfo info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(player.getUUID());
			String ping = info == null ? "-" : info.getLatency() + " ms";
			Ui.round(g, x, y, Element.INFO.w, Element.INFO.h, 6, Ui.PANEL);
			g.text(mc.font, mc.getFps() + " FPS  " + ping + "  " + CLICKS.size() + " CPS", x + 6, y + 6, Ui.TEXT, true);
			g.text(mc.font, "XYZ " + player.getBlockX() + " " + player.getBlockY() + " " + player.getBlockZ(), x + 6, y + 19, Ui.MUTED, true);
		}
	}
}
