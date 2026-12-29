package pl.koks.pvp;

enum Feature {
	HIT_EFFECTS("Efekty uderzenia", "Pierścień, przy krytyku złoty z iskrami", true),
	HITMARKER("Hitmarker", "Znacznik przy celowniku i napis KRYT!", true),
	TARGET_HUD("TargetHUD", "Zdrowie przeciwnika, którego widzisz", true),
	ARMOR("Status zbroi", "Zbroja i jej wytrzymałość", true),
	ARMOR_WARN("Ostrzeżenie o zbroi", "Gdy element ma mniej niż 15%", true),
	ITEMS("Licznik przedmiotów", "Totemy, złote jabłka, perły i strzały", true),
	INFO("Info HUD", "FPS, ping, CPS i koordynaty", true),
	FPS_BOOST("FPS Boost", "Wyłącza chmury i cienie bytów", false);

	final String title;
	final String description;
	final boolean byDefault;

	Feature(String title, String description, boolean byDefault) {
		this.title = title;
		this.description = description;
		this.byDefault = byDefault;
	}
}
