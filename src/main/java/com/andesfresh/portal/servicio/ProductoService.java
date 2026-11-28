package com.andesfresh.portal.servicio;

import com.andesfresh.portal.excepcion.ProductoNoEncontradoException;
import com.andesfresh.portal.modelo.Producto;
import com.andesfresh.portal.repositorio.ProductoRepository;
import com.andesfresh.portal.repositorio.ResumenCategoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {

    public static final int TAMANO_PAGINA = 10;

    private final ProductoRepository repo;

    public ProductoService(ProductoRepository repo) {
        this.repo = repo;
    }

    // ---------- Consulta ----------
    /** Catálogo paginado: 10 por página, ordenado por ID descendente. */
    public Page<Producto> listarPaginado(int pagina) {
        return repo.findAll(PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, Sort.by("id").descending()));
    }

    /** Sin paginar: para API REST y reportes (CSV, Excel, PDF). */
    public List<Producto> listarTodos() {
        return repo.findAll(Sort.by("id"));
    }

    public Producto buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new ProductoNoEncontradoException(id));
    }

    public Optional<Producto> buscarOpcional(Long id) {
        return repo.findById(id);
    }

    public long contar() {
        return repo.count();
    }

    // ---------- Escritura ----------
    public Producto guardar(Producto producto) {
        return repo.save(producto);
    }

    /**
     * Carga masiva: descarta las filas vacías (sin nombre), valida las restantes
     * y guarda todo con saveAll() en una sola operación.
     */
    public List<Producto> guardarLote(List<Producto> productos) {
        productos.removeIf(p -> p.getNombre() == null || p.getNombre().isBlank());
        for (Producto p : productos) {
            if (p.getPrecio() == null || p.getPrecio() <= 0) {
                throw new IllegalArgumentException(
                        "El producto '" + p.getNombre() + "' necesita un precio mayor que cero.");
            }
            if (p.getCantidad() == null || p.getCantidad() < 0) {
                throw new IllegalArgumentException(
                        "El producto '" + p.getNombre() + "' necesita una cantidad válida.");
            }
        }
        return repo.saveAll(productos);
    }

    public void eliminar(Long id) {
        buscar(id); // lanza ProductoNoEncontradoException (404) si no existe
        repo.deleteById(id);
    }

    // ---------- Monitoreo de inventario ----------
    /** Productos con stock menor al umbral, ordenados del más crítico al menos crítico. */
    public List<Producto> listarStockBajo(int umbral) {
        return repo.findByCantidadLessThanOrderByCantidadAsc(umbral);
    }

    /** Registra un ingreso de mercadería: suma las unidades al stock actual. */
    public Producto reponerStock(Long id, int unidades) {
        if (unidades <= 0 || unidades > 100_000) {
            throw new IllegalArgumentException("Las unidades a reponer deben estar entre 1 y 100,000.");
        }
        Producto producto = buscar(id); // 404 si no existe
        producto.setCantidad(producto.getCantidad() + unidades);
        return repo.save(producto);
    }

    // ---------- Consultas tipo reporte ----------
    public List<String> listarMarcas() {
        return repo.listarMarcas();
    }

    public List<String> listarCategorias() {
        return repo.listarCategorias();
    }

    /** Filtros opcionales: un texto vacío o en blanco se convierte en null (no filtra). */
    public List<Producto> filtrar(String marca, String categoria) {
        return repo.buscar(vacioANulo(marca), vacioANulo(categoria));
    }

    public List<ResumenCategoria> resumenPorCategoria() {
        return repo.resumenPorCategoria();
    }

    public double valorTotalInventario() {
        return resumenPorCategoria().stream()
                .mapToDouble(r -> r.getValor() == null ? 0.0 : r.getValor())
                .sum();
    }

    private String vacioANulo(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }
}
