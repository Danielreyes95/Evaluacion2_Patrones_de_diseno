package cl.patrones.taller.u2.tienda.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import cl.patrones.taller.u2.bodegaje.domain.Producto;
import cl.patrones.taller.u2.bodegaje.domain.Stock;
import cl.patrones.taller.u2.bodegaje.service.BodegajeService;
import cl.patrones.taller.u2.catalogo.domain.Aviso;
import cl.patrones.taller.u2.catalogo.domain.Categoria;
import cl.patrones.taller.u2.catalogo.domain.Clasificacion;
import cl.patrones.taller.u2.catalogo.repository.ClasificacionRepository;
import cl.patrones.taller.u2.catalogo.service.CategoriaService;

@Controller
public class TiendaController {

	private final BodegajeService bodegajeService;
	private final CategoriaService categoriaService;
	private final ClasificacionRepository clasificacionRepository;

	public TiendaController(
			BodegajeService bodegajeService,
			CategoriaService categoriaService,
			ClasificacionRepository clasificacionRepository
	) {
		this.bodegajeService = bodegajeService;
		this.categoriaService = categoriaService;
		this.clasificacionRepository = clasificacionRepository;
	}

	@GetMapping("/")
	public String inicio(Model model) {
		List<Aviso> avisos = bodegajeService.getProductos()
				.stream()
				.map(this::adaptarProductoAAviso)
				.toList();

		model.addAttribute("avisos", avisos);

		return "inicio";
	}

	@GetMapping("/categoria/{categoriaId}/{slug}")
	public String categoria(
			@PathVariable(name = "categoriaId") Long categoriaId,
			@PathVariable(name = "slug") String slug,
			Model model
	) {
		List<Clasificacion> clasificaciones = clasificacionRepository.findByCategoriaId(categoriaId);

		List<String> skus = clasificaciones.stream()
				.map(Clasificacion::getSku)
				.toList();

		List<Aviso> avisos = bodegajeService.getProductosBySku(skus.toArray(new String[0]))
				.stream()
				.map(this::adaptarProductoAAviso)
				.toList();

		Categoria categoria = categoriaService.getCategorias()
				.stream()
				.filter(c -> c.getId().equals(categoriaId))
				.findFirst()
				.orElse(null);

		model.addAttribute("avisos", avisos);
		model.addAttribute("categoria", categoria);

		return "categoria";
	}

	private Aviso adaptarProductoAAviso(Producto producto) {
		Aviso aviso = new Aviso();

		aviso.setSku(producto.getSku());
		aviso.setTitulo(producto.getNombre());
		aviso.setImagen(producto.getImagen());
		aviso.setPrecio(Math.round(producto.getCosto() * 1.3));

		int stockTotal = producto.getInventario()
				.stream()
				.mapToInt(Stock::getCantidad)
				.sum();

		aviso.setStock(stockTotal);

		clasificacionRepository.findFirstBySku(producto.getSku())
				.ifPresent(clasificacion -> aviso.setCategoria(clasificacion.getCategoria()));

		return aviso;
	}

	@GetMapping("/ingresar")
	public String login() {
		return "login";
	}

	@GetMapping("/ubicacion")
	public String ubicacion() {
		return "ubicacion";
	}

	@GetMapping("/contacto")
	public String contacto() {
		return "contacto";
	}
}