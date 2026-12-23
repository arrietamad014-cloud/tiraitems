package com.tiraitems;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;

/** Items elegidos, guardados en config/tiraitems.txt (un id por linea). */
public final class Seleccion {
	private static final Logger LOG = LoggerFactory.getLogger("tiraitems");
	private static final Path ARCHIVO = FabricLoader.getInstance().getConfigDir().resolve("tiraitems.txt");
	private static final Set<String> IDS = new LinkedHashSet<>();

	private Seleccion() {
	}

	private static String id(Item item) {
		return BuiltInRegistries.ITEM.getKey(item).toString();
	}

	public static boolean contiene(Item item) {
		return IDS.contains(id(item));
	}

	public static void alternar(Item item) {
		String id = id(item);
		if (!IDS.remove(id)) {
			IDS.add(id);
		}
	}

	public static void limpiar() {
		IDS.clear();
	}

	public static int cantidad() {
		return IDS.size();
	}

	public static void cargar() {
		if (!Files.exists(ARCHIVO)) {
			return;
		}
		try {
			for (String linea : Files.readAllLines(ARCHIVO, StandardCharsets.UTF_8)) {
				if (!linea.isBlank()) {
					IDS.add(linea.trim());
				}
			}
		} catch (IOException e) {
			LOG.warn("No se pudo leer {}", ARCHIVO, e);
		}
	}

	public static void guardar() {
		try {
			Files.write(ARCHIVO, IDS, StandardCharsets.UTF_8);
		} catch (IOException e) {
			LOG.warn("No se pudo guardar {}", ARCHIVO, e);
		}
	}
}
