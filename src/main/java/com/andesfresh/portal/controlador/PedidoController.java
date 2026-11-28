package com.andesfresh.portal.controlador;

import com.andesfresh.portal.modelo.DetallePedido;
import com.andesfresh.portal.modelo.Pedido;
import com.andesfresh.portal.modelo.Producto;
import com.andesfresh.portal.servicio.PedidoService;
import com.andesfresh.portal.servicio.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;
    private final ProductoService productoService;

    public PedidoController(PedidoService pedidoService, ProductoService productoService) {
        this.pedidoService = pedidoService;
        this.productoService = productoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("pedidos", pedidoService.listar());
        return "pedidos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        Pedido pedido = new Pedido();
        pedido.getDetalles().add(new DetallePedido()); // 1 fila inicial
        prepararFormulario(model, pedido);
        return "pedidos/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("pedido") Pedido pedido,
                          BindingResult resultado,
                          Model model,
                          RedirectAttributes flash) {
        String error;
        if (resultado.hasErrors()) {
            error = "Revise las cantidades: deben ser números enteros.";
        } else {
            try {
                pedido.setId(null);
                pedido.getDetalles().removeIf(d -> d == null);
                pedido.getDetalles().forEach(d -> d.setId(null));
                Pedido guardado = pedidoService.crear(pedido);
                flash.addFlashAttribute("mensaje",
                        "Pedido N.º " + guardado.getId() + " registrado con "
                                + guardado.getDetalles().size() + " producto(s).");
                return "redirect:/pedidos";
            } catch (IllegalArgumentException ex) {
                error = ex.getMessage();
            }
        }
        if (pedido.getDetalles().isEmpty()) {
            pedido.getDetalles().add(new DetallePedido());
        }
        model.addAttribute("error", error);
        prepararFormulario(model, pedido);
        return "pedidos/formulario";
    }

    private void prepararFormulario(Model model, Pedido pedido) {
        List<String> nombres = productoService.listarTodos().stream()
                .map(Producto::getNombre)
                .distinct()
                .toList();
        model.addAttribute("pedido", pedido);
        model.addAttribute("nombresProductos", nombres);
    }
}
