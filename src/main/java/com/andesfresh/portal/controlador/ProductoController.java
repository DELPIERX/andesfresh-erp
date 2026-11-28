package com.andesfresh.portal.controlador;

import com.andesfresh.portal.dto.LoteProductoForm;
import com.andesfresh.portal.modelo.Producto;
import com.andesfresh.portal.servicio.ProductoService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    private static final int FILAS_LOTE = 3;

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // ---------- Catálogo ----------
    @GetMapping
    public String listar(@RequestParam(name = "page", defaultValue = "0") int page, Model model) {
        Page<Producto> pagina = productoService.listarPaginado(page);
        model.addAttribute("pagina", pagina);
        return "productos/lista";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("producto", productoService.buscar(id)); // 404 si no existe
        return "productos/detalle";
    }

    // ---------- Alta individual (ADMIN por SecurityConfig) ----------
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("producto", new Producto());
        return "productos/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("producto") Producto producto,
                          BindingResult resultado,
                          Model model,
                          RedirectAttributes flash) {
        String error = null;
        if (resultado.hasErrors()) {
            error = "Revise los valores numéricos (precio y cantidad).";
        } else if (producto.getNombre() == null || producto.getNombre().isBlank()) {
            error = "El nombre es obligatorio.";
        } else if (producto.getPrecio() == null || producto.getPrecio() <= 0) {
            error = "El precio debe ser mayor que cero.";
        } else if (producto.getCantidad() == null || producto.getCantidad() < 0) {
            error = "La cantidad no puede ser negativa.";
        }
        if (error != null) {
            model.addAttribute("error", error);
            return "productos/formulario";
        }
        producto.setId(null); // este formulario solo crea productos nuevos
        Producto guardado = productoService.guardar(producto);
        flash.addFlashAttribute("mensaje", "Producto '" + guardado.getNombre() + "' registrado correctamente.");
        return "redirect:/productos";
    }

    // ---------- Carga masiva (ADMIN por SecurityConfig) ----------
    @GetMapping("/lote")
    public String formularioLote(Model model) {
        LoteProductoForm lote = new LoteProductoForm();
        completarFilas(lote);
        model.addAttribute("lote", lote);
        return "productos/lote";
    }

    @PostMapping("/lote")
    public String guardarLote(@ModelAttribute("lote") LoteProductoForm lote,
                              BindingResult resultado,
                              Model model,
                              RedirectAttributes flash) {
        String error;
        if (resultado.hasErrors()) {
            error = "Revise los valores numéricos (precio y cantidad).";
        } else {
            try {
                lote.getProductos().removeIf(p -> p == null);
                lote.getProductos().forEach(p -> p.setId(null));
                List<Producto> guardados = productoService.guardarLote(lote.getProductos());
                if (!guardados.isEmpty()) {
                    flash.addFlashAttribute("mensaje",
                            "Se registraron " + guardados.size() + " producto(s) correctamente.");
                    return "redirect:/productos";
                }
                error = "No ingresó ningún producto: complete al menos el nombre de una fila.";
            } catch (IllegalArgumentException ex) {
                error = ex.getMessage();
            }
        }
        completarFilas(lote);
        model.addAttribute("error", error);
        return "productos/lote";
    }

    // ---------- Eliminación (solo ADMIN, validado también en el método) ----------
    @PostMapping("/{id}/eliminar")
    @PreAuthorize("hasRole('ADMIN')")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        productoService.eliminar(id); // 404 si no existe
        flash.addFlashAttribute("mensaje", "Producto " + id + " eliminado.");
        return "redirect:/productos";
    }

    // ---------- Reposición de stock (solo ADMIN, validado también en el método) ----------
    @PostMapping("/{id}/reponer")
    @PreAuthorize("hasRole('ADMIN')")
    public String reponer(@PathVariable Long id,
                          @RequestParam("unidades") int unidades,
                          RedirectAttributes flash) {
        try {
            Producto actualizado = productoService.reponerStock(id, unidades);
            flash.addFlashAttribute("mensaje", "Reposición registrada: '" + actualizado.getNombre()
                    + "' ahora tiene " + actualizado.getCantidad() + " unidades en stock.");
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/inicio";
    }

    /** Garantiza al menos 3 filas visibles en el formulario de carga masiva. */
    private void completarFilas(LoteProductoForm lote) {
        while (lote.getProductos().size() < FILAS_LOTE) {
            lote.getProductos().add(new Producto());
        }
    }
}
