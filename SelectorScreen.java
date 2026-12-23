package com.tiraitems;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SelectorScreen extends Screen {
	private static final int CELDA = 20;
	private static final int ARRIBA = 50;

	private final List<ItemStack> visibles = new ArrayList<>();
	private EditBox buscador;
	private String texto = "";
	private boolean soloElegidos = false;
	private int columnas;
	private int filas;
	private int izquierda;
	private int fila = 0;

	public SelectorScreen() {
		super(Component.translatable("tiraitems.titulo"));
	}

	@Override
	protected void init() {
		columnas = Math.max(1, Math.min(14, (width - 20) / CELDA));
		filas = Math.max(1, (height - ARRIBA - 36) / CELDA);
		izquierda = (width - columnas * CELDA) / 2;

		buscador = new EditBox(font, width / 2 - 100, 22, 200, 20, Component.translatable("tiraitems.buscar"));
		buscador.setHint(Component.translatable("tiraitems.buscar"));
		buscador.setValue(texto);
		buscador.setResponder(valor -> {
			texto = valor;
			fila = 0;
			filtrar();
		});
		addRenderableWidget(buscador);
		setInitialFocus(buscador);

		int y = height - 28;
		addRenderableWidget(Button.builder(textoFiltro(), boton -> {
			soloElegidos = !soloElegidos;
			boton.setMessage(textoFiltro());
			fila = 0;
			filtrar();
		}).bounds(width / 2 - 155, y, 100, 20).build());
		addRenderableWidget(Button.builder(Component.translatable("tiraitems.limpiar"), boton -> {
			Seleccion.limpiar();
			filtrar();
		}).bounds(width / 2 - 50, y, 100, 20).build());
		addRenderableWidget(Button.builder(Component.translatable("gui.done"), boton -> onClose())
				.bounds(width / 2 + 55, y, 100, 20).build());

		filtrar();
	}

	private Component textoFiltro() {
		return Component.translatable(soloElegidos ? "tiraitems.ver_todos" : "tiraitems.ver_elegidos");
	}

	private void filtrar() {
		visibles.clear();
		String busqueda = texto.toLowerCase(Locale.ROOT).trim();
		for (Item item : BuiltInRegistries.ITEM) {
			if (item == Items.AIR || (soloElegidos && !Seleccion.contiene(item))) {
				continue;
			}
			ItemStack stack = new ItemStack(item);
			// Busca por nombre traducido o por id (ej: "cobblestone").
			if (stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(busqueda)
					|| BuiltInRegistries.ITEM.getKey(item).toString().contains(busqueda)) {
				visibles.add(stack);
			}
		}
		fila = Math.min(fila, maxFila());
	}

	private int maxFila() {
		return Math.max(0, (visibles.size() + columnas - 1) / columnas - filas);
	}

	private int indiceEn(double x, double y) {
		if (x < izquierda || y < ARRIBA || x >= izquierda + columnas * CELDA || y >= ARRIBA + filas * CELDA) {
			return -1;
		}
		int indice = (fila + (int) (y - ARRIBA) / CELDA) * columnas + (int) (x - izquierda) / CELDA;
		return indice < visibles.size() ? indice : -1;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		graphics.drawCenteredString(font, Component.translatable("tiraitems.titulo_contador", Seleccion.cantidad()),
				width / 2, 8, 0xFFFFFFFF);

		int primero = fila * columnas;
		int ultimo = Math.min(visibles.size(), primero + columnas * filas);
		for (int i = primero; i < ultimo; i++) {
			int x = izquierda + ((i - primero) % columnas) * CELDA;
			int y = ARRIBA + ((i - primero) / columnas) * CELDA;
			ItemStack stack = visibles.get(i);
			// Verde = elegido.
			graphics.fill(x + 1, y + 1, x + CELDA - 1, y + CELDA - 1,
					Seleccion.contiene(stack.getItem()) ? 0xFF2E9E3F : 0x60FFFFFF);
			graphics.renderItem(stack, x + 2, y + 2);
		}

		int encima = indiceEn(mouseX, mouseY);
		if (encima >= 0) {
			graphics.setTooltipForNextFrame(font, visibles.get(encima).getHoverName(), mouseX, mouseY);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		int indice = indiceEn(event.x(), event.y());
		if (event.button() == 0 && indice >= 0) {
			Seleccion.alternar(visibles.get(indice).getItem());
			if (soloElegidos) {
				filtrar();
			}
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		fila = Math.max(0, Math.min(maxFila(), fila - (int) Math.signum(scrollY)));
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		// La misma tecla cierra el menu, salvo que se este escribiendo en el buscador.
		if (!buscador.isFocused() && TiraItemsClient.abrirMenu.matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public void removed() {
		Seleccion.guardar();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
