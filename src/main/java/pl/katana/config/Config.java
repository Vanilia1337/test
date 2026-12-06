package pl.katana.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import pl.katana.KatanaClient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Zapis ustawien do .minecraft/config/katana.json */
public final class Config {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("katana.json");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public static class ModuleCfg {
		public boolean enabled = true;
		public int x, y;
		public float scale = 1f;
	}

	public static class Data {
		public Map<String, ModuleCfg> modules = new HashMap<>();
		/** typ kosmetyku (np. "wings") -> id kosmetyku */
		public Map<String, String> equipped = new HashMap<>();
	}

	public static Data data = new Data();

	private Config() {}

	public static void load() {
		try {
			if (Files.exists(FILE)) {
				Data d = GSON.fromJson(Files.readString(FILE), Data.class);
				if (d != null) data = d;
			}
		} catch (Exception e) {
			KatanaClient.LOGGER.error("Nie udalo sie wczytac configu", e);
		}
	}

	public static void save() {
		try {
			pl.katana.module.ModuleManager.capture();
			Files.writeString(FILE, GSON.toJson(data));
		} catch (IOException e) {
			KatanaClient.LOGGER.error("Nie udalo sie zapisac configu", e);
		}
	}
}
