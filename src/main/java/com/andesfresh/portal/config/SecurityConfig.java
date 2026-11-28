package com.andesfresh.portal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // CSRF desactivado solo en la API (curl: POST, PUT, DELETE) y en la consola H2
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**", "/h2-console/**"))
            // La consola H2 se muestra dentro de frames: se desactiva X-Frame-Options (solo entornos de prueba)
            .headers(headers -> headers.frameOptions(frame -> frame.disable()))
            .authorizeHttpRequests(auth -> auth
                // Rutas públicas
                .requestMatchers("/login", "/registro", "/css/**", "/js/**", "/error",
                                 "/api/**", "/h2-console/**").permitAll()
                // Rutas exclusivas de ADMIN
                .requestMatchers("/productos/nuevo", "/productos/guardar", "/productos/lote", "/productos/*/reponer",
                                 "/usuarios/**",
                                 "/empleados/nuevo", "/empleados/editar/**",
                                 "/empleados/guardar", "/empleados/eliminar/**").hasRole("ADMIN")
                // Todo lo demás exige sesión iniciada
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/inicio", true)
                .permitAll())
            // POST /logout (cerrar sesión) y POST /logout?switch=true (cambiar de cuenta / rol)
            .logout(logout -> logout
                .logoutSuccessHandler((request, response, authentication) ->
                    response.sendRedirect(request.getContextPath()
                        + (request.getParameter("switch") != null ? "/login?switch=true" : "/login?logout")))
                .permitAll())
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/acceso-denegado"));
        return http.build();
    }
}
