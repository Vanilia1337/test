package pl.katana.cosmetics;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import pl.katana.KatanaClient;
import pl.katana.config.Config;

import java.io.InputStreamReader;
import java.util.*;

/**
 * Wczytuje liste kosmetykow z assets/katana/cosmetics.json i pamieta, co masz zalozone.
 * Nowy kosmetyk = nowy wpis w JSON + PNG w textures/cosmetics/ (patrz README).
 */
public final class CosmeticManager {
	private static final Map<String, Cosmetic> ALL = new LinkedHashMap<>();

	private static class Raw {
		String id, type, name, rarity, model;
		boolean glow;
	}

	private CosmeticManager() {}

	public static void load() {
		try (var in = CosmeticManager.class.getResourceAsStream("/assets/katana/cosmetics.json")) {
			if (in == null) throw new IllegalStateException("brak cosmetics.json");
			List<Raw> raws = new Gson().fromJson(new InputStreamReader(in), new TypeToken<List<Raw>>() {}.getType());
			for (Raw r : raws) {
				ALL.put(r.id, new Cosmetic(r.id, CosmeticType.valueOf(r.type.toUpperCase(Locale.ROOT)), r.name,
						Rarity.valueOf(r.rarity.toUpperCase(Locale.ROOT)), r.model, r.glow));
			}
			KatanaClient.LOGGER.info("Wczytano {} kosmetykow", ALL.size());
		} catch (Exception e) {
			KatanaClient.LOGGER.error("Blad wczytywania kosmetykow", e);
		}
	}

	public static List<Cosmetic> ofType(CosmeticType t) {
		return ALL.values().stream().filter(c -> c.type() == t).toList();
	}

	public static boolean isEquipped(Cosmetic c) {
		return c.id().equals(Config.data.equipped.get(c.type().name()));
	}

	public static void toggle(Cosmetic c) {
		if (isEquipped(c)) Config.data.equipped.remove(c.type().name());
		else Config.data.equipped.put(c.type().name(), c.id());
		Config.save();
	}

	/** Kosmetyki zalozone przez lokalnego gracza. */
	public static Collection<Cosmetic> equippedLocal() {
		List<Cosmetic> out = new ArrayList<>();
		for (Map.Entry<String, String> e : Config.data.equipped.entrySet()) {
			Cosmetic c = ALL.get(e.getValue());
			if (c != null) out.add(c);
		}
		return out;
	}

	// TODO (backend): equippedFor(UUID) pobierane z Twojego API, zeby inni gracze z modem widzieli Twoje kosmetyki.
}
