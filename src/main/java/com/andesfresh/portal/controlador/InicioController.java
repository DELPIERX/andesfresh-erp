package com.andesfresh.portal.controlador;

import com.andesfresh.portal.servicio.EmpleadoService;
import com.andesfresh.portal.servicio.PedidoService;
import com.andesfresh.portal.servicio.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    /** Productos con menos unidades que este valor aparecen en el monitoreo de reposición. */
    private static final int UMBRAL_STOCK = 60;
    /** Por debajo de este valor el stock se considera crítico (alerta roja). */
    private static final int UMBRAL_CRITICO = 30;

    private final ProductoService productoService;
    private final EmpleadoService empleadoService;
    private final PedidoService pedidoService;

    public InicioController(ProductoService productoService,
                            EmpleadoService empleadoService,
                            PedidoService pedidoService) {
        this.productoService = productoService;
        this.empleadoService = empleadoService;
        this.pedidoService = pedidoService;
    }

    @GetMapping("/")
    public String raiz() {
        return "redirect:/inicio";
    }

    @GetMapping("/inicio")
    public String inicio(Model model) {
        model.addAttribute("totalProductos", productoService.contar());
        model.addAttribute("valorInventario", productoService.valorTotalInventario());
        model.addAttribute("totalEmpleados", empleadoService.contar());
        model.addAttribute("totalPedidos", pedidoService.listar().size());
        model.addAttribute("stockBajo", productoService.listarStockBajo(UMBRAL_STOCK));
        model.addAttribute("umbralStock", UMBRAL_STOCK);
        model.addAttribute("umbralCritico", UMBRAL_CRITICO);
        return "inicio";
    }

    /** Gateway de integraciones B2B: pruebas en vivo de la API REST (usuarios autenticados). */
    @GetMapping("/api-tester")
    public String apiTester() {
        return "api/tester";
    }
}
