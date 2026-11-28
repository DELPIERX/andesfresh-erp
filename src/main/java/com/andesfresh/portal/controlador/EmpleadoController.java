package com.andesfresh.portal.controlador;

import com.andesfresh.portal.modelo.Empleado;
import com.andesfresh.portal.servicio.EmpleadoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/empleados")
public class EmpleadoController {

    private final EmpleadoService empleadoService;

    public EmpleadoController(EmpleadoService empleadoService) {
        this.empleadoService = empleadoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("empleados", empleadoService.listar());
        return "empleados/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("empleado", new Empleado());
        return "empleados/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        return empleadoService.buscarPorId(id)
                .map(e -> {
                    model.addAttribute("empleado", e);
                    return "empleados/form";
                })
                .orElseGet(() -> {
                    flash.addFlashAttribute("error", "No existe el empleado con código " + id + ".");
                    return "redirect:/empleados";
                });
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("empleado") Empleado empleado,
                          BindingResult resultado,
                          RedirectAttributes flash) {
        if (resultado.hasErrors()) {
            return "empleados/form"; // vuelve al formulario mostrando los errores
        }
        boolean esNuevo = empleado.getId() == null;
        empleadoService.guardar(empleado);
        flash.addFlashAttribute("mensaje", esNuevo
                ? "Empleado registrado correctamente."
                : "Empleado actualizado correctamente.");
        return "redirect:/empleados";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        if (empleadoService.buscarPorId(id).isEmpty()) {
            flash.addFlashAttribute("error", "No existe el empleado con código " + id + ".");
        } else {
            empleadoService.eliminar(id);
            flash.addFlashAttribute("mensaje", "Empleado eliminado.");
        }
        return "redirect:/empleados";
    }
}
