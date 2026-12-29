package pl.koks.pvp;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Panel w stylu iOS: lista funkcji z przełącznikami. */
final class PanelScreen extends Screen {
	private static final int W = 360;
	private static final int H = 216;
	private static final int ROW = 40;
	private final long opened = System.currentTimeMillis();

	PanelScreen() {
		super(Component.literal("KoksPvP"));
	}

	private int left() {
		return (width - W) / 2;
	}

	private int top() {
		return (height - H) / 2;
	}

	private int cardX(int i) {
		return left() + 8 + (i % 2) * 174;
	}

	private int cardY(int i) {
		return top() + 28 + (i / 2) * (ROW + 4);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		float t = Math.min(1F, (System.currentTimeMillis() - opened) / 180F);
		int slide = (int) ((1 - t) * (1 - t) * 14);
		int x = left();
		int y = top() + slide;
		g.fill(0, 0, width, height, 0x60000000);
		Ui.round(g, x, y, W, H, 12, Ui.PANEL);
		g.text(font, "KoksPvP", x + 12, y + 10, Ui.ACCENT, true);
		g.text(font, "Edytuj HUD >", x + W - 82, y + 10, Ui.MUTED, true);

		Feature[] all = Feature.values();
		for (int i = 0; i < all.length; i++) {
			int cx = cardX(i);
			int cy = cardY(i) + slide;
			boolean on = Config.on(all[i]);
			Ui.round(g, cx, cy, 170, ROW, 8, Ui.CARD);
			g.text(font, all[i].title, cx + 8, cy + 7, Ui.TEXT, true);
			Ui.round(g, cx + 140, cy + 6, 24, 12, 6, on ? Ui.GREEN : 0xFF48484A);
			Ui.round(g, cx + (on ? 153 : 141), cy + 7, 10, 10, 5, Ui.TEXT);
			if (mouseX >= cx && mouseX < cx + 170 && mouseY >= cy && mouseY < cy + ROW) {
				g.centeredText(font, all[i].description, width / 2, y + H + 6, Ui.TEXT);
			}
		}
		super.extractRenderState(g, mouseX, mouseY, delta);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mx = event.x();
		double my = event.y();
		if (event.button() == 0) {
			if (mx >= left() + W - 86 && mx < left() + W - 8 && my >= top() + 4 && my < top() + 24) {
				minecraft.gui.setScreen(new HudEditorScreen());
				return true;
			}
			Feature[] all = Feature.values();
			for (int i = 0; i < all.length; i++) {
				if (mx >= cardX(i) && mx < cardX(i) + 170 && my >= cardY(i) && my < cardY(i) + ROW) {
					Config.toggle(all[i]);
					return true;
				}
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
