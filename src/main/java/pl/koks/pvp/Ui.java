package pl.koks.pvp;

import net.minecraft.client.gui.GuiGraphicsExtractor;

final class Ui {
	static final int PANEL = 0xF01C1C1E;
	static final int CARD = 0xF02C2C2E;
	static final int TEXT = 0xFFFFFFFF;
	static final int MUTED = 0xFF8E8E93;
	static final int ACCENT = 0xFF0A84FF;
	static final int GREEN = 0xFF30D158;
	static final int GOLD = 0xFFFFC53D;
	static final int RED = 0xFFFF453A;

	/** Prostokąt z zaokrąglonymi rogami, rysowany poziomymi paskami. */
	static void round(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
		r = Math.min(r, Math.min(w, h) / 2);
		for (int i = 0; i < r; i++) {
			double dy = r - i - 0.5;
			int inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
			g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
			g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
		}
		g.fill(x, y + r, x + w, y + h - r, color);
	}
}
