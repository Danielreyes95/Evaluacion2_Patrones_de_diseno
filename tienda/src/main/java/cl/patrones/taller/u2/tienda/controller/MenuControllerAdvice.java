package cl.patrones.taller.u2.tienda.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import cl.patrones.taller.u2.catalogo.domain.Categoria;
import cl.patrones.taller.u2.catalogo.service.CategoriaService;
import cl.patrones.taller.u2.tienda.menu.CategoriaItemMenu;
import cl.patrones.taller.u2.tienda.menu.EnlaceItemMenu;
import cl.patrones.taller.u2.tienda.menu.ItemMenu;
import cl.patrones.taller.u2.tienda.menu.util.Slugger;

@ControllerAdvice
public class MenuControllerAdvice {

	private final CategoriaService categoriaService;

	public MenuControllerAdvice(CategoriaService categoriaService) {
		this.categoriaService = categoriaService;
	}

	@ModelAttribute("menu")
	public List<ItemMenu> menu() {
		List<ItemMenu> menu = new ArrayList<>();

		menu.add(new EnlaceItemMenu("Inicio", "/"));

		CategoriaItemMenu categoriasMenu = new CategoriaItemMenu("Categorías", "/categoria");

		for (Categoria categoria : categoriaService.getCategorias()) {
			categoriasMenu.agregarItem(crearItemCategoria(categoria));
		}

		menu.add(categoriasMenu);
		menu.add(new EnlaceItemMenu("Ubicación", "/ubicacion"));
		menu.add(new EnlaceItemMenu("Contacto", "/contacto"));

		return menu;
	}

	private ItemMenu crearItemCategoria(Categoria categoria) {
		String slug = Slugger.slugify(categoria.getNombre());
		String url = "/categoria/" + categoria.getId() + "/" + slug;

		CategoriaItemMenu item = new CategoriaItemMenu(categoria.getNombre(), url);

		for (Categoria hija : categoriaService.getCategoriaPorId(categoria.getId())) {
			item.agregarItem(crearItemCategoria(hija));
		}

		return item;
	}
}