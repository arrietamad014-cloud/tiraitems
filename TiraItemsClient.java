package com.tiraitems;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class TiraItemsClient implements ClientModInitializer {
	// Slots del inventario del jugador: 9-35 mochila, 36-44 barra rapida, 45 mano izquierda.
	// Los slots 5-8 (armadura puesta) quedan fuera a proposito.
	private static final int PRIMER_SLOT = 9;
	private static final int ULTIMO_SLOT = 45;

	public static KeyMapping abrirMenu;
	private static KeyMapping tirarItems;

	@Override
	public void onInitializeClient() {
		Seleccion.cargar();

		KeyMapping.Category categoria = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("tiraitems", "general"));

		abrirMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.tiraitems.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_KP_4, categoria));
		tirarItems = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.tiraitems.tirar", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_KP_3, categoria));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (abrirMenu.consumeClick()) {
				if (client.player != null && client.screen == null) {
					client.setScreen(new SelectorScreen());
				}
			}
			while (tirarItems.consumeClick()) {
				tirar(client);
			}
		});
	}

	private static void tirar(Minecraft client) {
		LocalPlayer player = client.player;
		if (player == null || client.gameMode == null || client.screen != null || player.isSpectator()) {
			return;
		}

		InventoryMenu menu = player.inventoryMenu;
		int pilas = 0;
		for (int slot = PRIMER_SLOT; slot <= ULTIMO_SLOT; slot++) {
			ItemStack stack = menu.getSlot(slot).getItem();
			if (!stack.isEmpty() && Seleccion.contiene(stack.getItem())) {
				// Boton 1 + THROW = lo mismo que Ctrl+Q: tira la pila entera.
				client.gameMode.handleInventoryMouseClick(menu.containerId, slot, 1, ClickType.THROW, player);
				pilas++;
			}
		}

		player.displayClientMessage(pilas == 0
				? Component.translatable("tiraitems.nada")
				: Component.translatable("tiraitems.tiradas", pilas), true);
	}
}
