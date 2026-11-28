package com.andesfresh.portal.controlador;

import com.andesfresh.portal.servicio.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/consultas")
public class ConsultaController {

    private final ProductoService productoService;

    public ConsultaController(ProductoService productoService) {
        this.productoService = productoService;
    }

    /** Combos de marca y categoría + resultados; ambos filtros son opcionales. */
    @GetMapping("/productos")
    public String productos(@RequestParam(name = "marca", required = false) String marca,
                            @RequestParam(name = "categoria", required = false) String categoria,
                            Model model) {
        model.addAttribute("marcas", productoService.listarMarcas());
        model.addAttribute("categorias", productoService.listarCategorias());
        model.addAttribute("marcaSel", marca == null ? "" : marca);
        model.addAttribute("categoriaSel", categoria == null ? "" : categoria);
        model.addAttribute("productos", productoService.filtrar(marca, categoria));
        return "consultas/productos";
    }

    @GetMapping("/resumen")
    public String resumen(Model model) {
        model.addAttribute("resumen", productoService.resumenPorCategoria());
        model.addAttribute("valorTotal", productoService.valorTotalInventario());
        return "consultas/resumen";
    }
}
