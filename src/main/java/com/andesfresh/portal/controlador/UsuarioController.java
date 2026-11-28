package com.andesfresh.portal.controlador;

import com.andesfresh.portal.servicio.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/registro")
    public String formularioRegistro() {
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@RequestParam("username") String username,
                            @RequestParam("password") String password,
                            @RequestParam(name = "aceptaPrivacidad", required = false) String aceptaPrivacidad,
                            Model model,
                            RedirectAttributes flash) {
        if (aceptaPrivacidad == null) {
            model.addAttribute("error", "Debe aceptar el tratamiento de datos personales (Ley N.° 29733) para registrarse.");
            model.addAttribute("username", username);
            return "registro";
        }
        try {
            usuarioService.registrar(username, password);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("username", username);
            return "registro";
        }
        flash.addFlashAttribute("mensaje", "Registro exitoso. Ya puede iniciar sesión.");
        return "redirect:/login";
    }

    /** Solo ADMIN (SecurityConfig). Muestra el hash BCrypt para evidenciar que no hay claves en texto. */
    @GetMapping("/usuarios")
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        return "usuarios/lista";
    }
}
