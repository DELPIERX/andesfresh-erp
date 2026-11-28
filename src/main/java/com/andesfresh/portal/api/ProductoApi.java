package com.andesfresh.portal.api;

import com.andesfresh.portal.modelo.Producto;
import com.andesfresh.portal.servicio.ProductoService;
import org.springframework.core.convert.ConversionFailedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

/**
 * API REST de productos para integraciones B2B. Responde siempre con ResponseEntity:
 * nunca devuelve las vistas HTML del GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/productos")
public class ProductoApi {

    private final ProductoService productoService;

    public ProductoApi(ProductoService productoService) {
        this.productoService = productoService;
    }

    // produces explícito: con jackson-dataformat-xml en el classpath, sin él un Accept: */* podría devolver XML
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Producto> listar() {
        return productoService.listarTodos();
    }

    @GetMapping(value = "/xml", produces = MediaType.APPLICATION_XML_VALUE)
    public List<Producto> listarXml() {
        return productoService.listarTodos();
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Producto> obtener(@PathVariable Long id) {
        return productoService.buscarOpcional(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> crear(@RequestBody Producto producto) {
        String error = validar(producto);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("error", error));
        }
        producto.setId(null); // el id lo genera la base de datos
        Producto guardado = productoService.guardar(producto);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(guardado.getId())
                .toUri();
        return ResponseEntity.created(ubicacion).body(guardado);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Producto producto) {
        if (productoService.buscarOpcional(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        String error = validar(producto);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("error", error));
        }
        producto.setId(id);
        return ResponseEntity.ok(productoService.guardar(producto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (productoService.buscarOpcional(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // ---------- Errores propios de la API (en JSON, no en HTML) ----------
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> cuerpoInvalido() {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("error", "El cuerpo de la solicitud no es un JSON válido."));
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, ConversionFailedException.class})
    public ResponseEntity<Map<String, String>> parametroInvalido() {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("error", "El identificador debe ser numérico."));
    }

    private String validar(Producto p) {
        if (p == null || p.getNombre() == null || p.getNombre().isBlank()) {
            return "El nombre es obligatorio.";
        }
        if (p.getPrecio() == null || p.getPrecio() <= 0) {
            return "El precio debe ser mayor que cero.";
        }
        if (p.getCantidad() == null || p.getCantidad() < 0) {
            return "La cantidad no puede ser negativa.";
        }
        return null;
    }
}
