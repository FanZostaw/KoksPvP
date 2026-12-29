package pl.koks.pvp;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Kliknij element, żeby go chwycić, kliknij drugi raz, żeby upuścić. */
final class HudEditorScreen extends Screen {
	private Hud.Element held;

	HudEditorScreen() {
		super(Component.literal("KoksPvP HUD"));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		if (held != null) {
			Config.set(held.name() + ".x", mouseX - held.w / 2);
			Config.set(held.name() + ".y", mouseY - held.h / 2);
		}
		g.fill(0, 0, width, height, 0x60000000);
		for (Hud.Element e : Hud.Element.values()) {
			Ui.round(g, e.x(width), e.y(height), e.w, e.h, 6, e == held ? Ui.ACCENT : Ui.CARD);
			g.centeredText(font, e.title, e.x(width) + e.w / 2, e.y(height) + e.h / 2 - 4, Ui.TEXT);
		}
		g.centeredText(font, "Kliknij, przesuń, kliknij. ESC zapisuje.", width / 2, 8, Ui.TEXT);
		super.extractRenderState(g, mouseX, mouseY, delta);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (held != null) {
			held = null;
			return true;
		}
		for (Hud.Element e : Hud.Element.values()) {
			int x = e.x(width);
			int y = e.y(height);
			if (event.x() >= x && event.x() < x + e.w && event.y() >= y && event.y() < y + e.h) {
				held = e;
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public void removed() {
		Config.save();
		super.removed();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
