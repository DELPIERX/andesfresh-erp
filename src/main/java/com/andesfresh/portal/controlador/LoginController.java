package com.andesfresh.portal.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    /** El POST /login lo procesa Spring Security; aquí solo se muestra el formulario. */
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
