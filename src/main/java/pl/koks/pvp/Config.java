package pl.koks.pvp;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

final class Config {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("kokspvp.properties");
	private static final Properties P = new Properties();

	static void load() {
		if (!Files.exists(FILE)) return;
		try (Reader r = Files.newBufferedReader(FILE)) {
			P.load(r);
		} catch (IOException e) {
			System.err.println("KoksPvP: nie udalo sie wczytac ustawien: " + e);
		}
	}

	static void save() {
		try (Writer w = Files.newBufferedWriter(FILE)) {
			P.store(w, "KoksPvP");
		} catch (IOException e) {
			System.err.println("KoksPvP: nie udalo sie zapisac ustawien: " + e);
		}
	}

	static boolean on(Feature f) {
		return Boolean.parseBoolean(P.getProperty(f.name(), String.valueOf(f.byDefault)));
	}

	static void toggle(Feature f) {
		P.setProperty(f.name(), String.valueOf(!on(f)));
		save();
	}

	static int get(String key, int def) {
		try {
			return Integer.parseInt(P.getProperty(key, String.valueOf(def)));
		} catch (NumberFormatException e) {
			return def;
		}
	}

	static void set(String key, int value) {
		P.setProperty(key, String.valueOf(value));
	}
}
