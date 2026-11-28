package com.andesfresh.portal.config;

import com.andesfresh.portal.modelo.DetallePedido;
import com.andesfresh.portal.modelo.Empleado;
import com.andesfresh.portal.modelo.Pedido;
import com.andesfresh.portal.modelo.Producto;
import com.andesfresh.portal.modelo.Rol;
import com.andesfresh.portal.modelo.Usuario;
import com.andesfresh.portal.repositorio.EmpleadoRepository;
import com.andesfresh.portal.repositorio.PedidoRepository;
import com.andesfresh.portal.repositorio.ProductoRepository;
import com.andesfresh.portal.repositorio.RolRepository;
import com.andesfresh.portal.repositorio.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/** Datos maestros iniciales: catálogo agroexportador, personal, pedidos corporativos, roles y usuarios. */
@Component
public class DataLoader implements CommandLineRunner {

    private final ProductoRepository productoRepo;
    private final EmpleadoRepository empleadoRepo;
    private final PedidoRepository pedidoRepo;
    private final RolRepository rolRepo;
    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder encoder;

    public DataLoader(ProductoRepository productoRepo, EmpleadoRepository empleadoRepo,
                      PedidoRepository pedidoRepo, RolRepository rolRepo,
                      UsuarioRepository usuarioRepo, PasswordEncoder encoder) {
        this.productoRepo = productoRepo;
        this.empleadoRepo = empleadoRepo;
        this.pedidoRepo = pedidoRepo;
        this.rolRepo = rolRepo;
        this.usuarioRepo = usuarioRepo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        cargarProductos();
        cargarEmpleados();
        cargarUsuarios();
        cargarPedidos();
    }

    private void cargarProductos() {
        productoRepo.saveAll(List.of(
                new Producto("Palta Hass Exportación Calibre 18", "Andes Select", "Frutas", 8.50, 240),
                new Producto("Espárrago Verde Fresco 500g", "Valle Norte", "Verduras", 9.90, 185),
                new Producto("Arándano Biloxi Bandeja 250g", "Sierra Viva", "Frutas", 14.50, 48),
                new Producto("Mango Kent Aéreo Caja 4kg", "Sol de Piura", "Frutas", 38.00, 120),
                new Producto("Quinua Blanca Perlada 1kg", "Altiplano Gold", "Granos", 11.90, 320),
                new Producto("Café Orgánico Chanchamayo 500g", "Selva Alta", "Café e Infusiones", 28.50, 22),
                new Producto("Uva Red Globe Sin Pepa 1kg", "Ica Sun", "Frutas", 13.90, 55),
                new Producto("Aceite de Oliva Extra Virgen 500ml", "Olivos del Sur", "Aceites y Conservas", 36.90, 140)));
    }

    private void cargarEmpleados() {
        empleadoRepo.saveAll(List.of(
                new Empleado("Carla", "Torres Vega", "Gerente Comercial", LocalDate.of(2021, 2, 1),
                        9500.0, "Av. La Molina 890, La Molina, Lima"),
                new Empleado("Rosa", "Quispe Huamán", "Jefa de Logística y Distribución", LocalDate.of(2022, 3, 14),
                        6200.0, "Calle Los Pinos 245, Bellavista, Callao"),
                new Empleado("Luis", "Mendoza Ríos", "Supervisor de Almacén y Cadena de Frío", LocalDate.of(2023, 7, 3),
                        4300.0, "Av. Colonial 1580, Cercado de Lima, Lima"),
                new Empleado("Jorge", "Salazar Paredes", "Analista de Comercio Exterior", LocalDate.of(2024, 5, 20),
                        4800.0, "Jr. Domingo Cueto 310, Jesús María, Lima"),
                new Empleado("Valeria", "Rojas Camacho", "Ejecutiva de Cuentas Corporativas", LocalDate.of(2025, 1, 10),
                        5100.0, "Av. La Marina 2450, San Miguel, Lima")));
    }

    private void cargarUsuarios() {
        Rol admin = rolRepo.save(new Rol("ADMIN"));
        Rol vendedor = rolRepo.save(new Rol("VENDEDOR"));

        crearUsuario("admin", "Admin2026", admin);
        crearUsuario("vendedor", "Venta2026", vendedor);
    }

    private void cargarPedidos() {
        Pedido supermercados = new Pedido();
        supermercados.setCliente("Supermercados Peruanos S.A. - CD Lurín");
        supermercados.addDetalle(detalle("Palta Hass Exportación Calibre 18", 120));
        supermercados.addDetalle(detalle("Espárrago Verde Fresco 500g", 80));
        supermercados.addDetalle(detalle("Uva Red Globe Sin Pepa 1kg", 45));

        Pedido cencosud = new Pedido();
        cencosud.setCliente("Cencosud Retail Perú S.A.");
        cencosud.addDetalle(detalle("Arándano Biloxi Bandeja 250g", 40));
        cencosud.addDetalle(detalle("Mango Kent Aéreo Caja 4kg", 60));
        cencosud.addDetalle(detalle("Quinua Blanca Perlada 1kg", 150));
        cencosud.addDetalle(detalle("Aceite de Oliva Extra Virgen 500ml", 48));

        pedidoRepo.saveAll(List.of(supermercados, cencosud));
    }

    private DetallePedido detalle(String producto, int cantidad) {
        DetallePedido d = new DetallePedido();
        d.setProducto(producto);
        d.setCantidad(cantidad);
        return d;
    }

    private void crearUsuario(String username, String clave, Rol rol) {
        Usuario u = new Usuario(username, encoder.encode(clave));
        u.getRoles().add(rol);
        usuarioRepo.save(u);
    }
}
