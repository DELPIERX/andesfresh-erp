package com.andesfresh.portal.servicio;

import com.andesfresh.portal.modelo.DetallePedido;
import com.andesfresh.portal.modelo.Pedido;
import com.andesfresh.portal.repositorio.PedidoRepository;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository repo;

    public PedidoService(PedidoRepository repo) {
        this.repo = repo;
    }

    /**
     * Guarda el pedido (maestro). Los detalles se guardan por cascade = ALL,
     * pero antes se enlaza cada detalle con su pedido (lado dueño de la relación).
     */
    @Transactional
    public Pedido crear(Pedido pedido) {
        if (pedido.getCliente() == null || pedido.getCliente().isBlank()) {
            throw new IllegalArgumentException("El cliente es obligatorio.");
        }
        pedido.getDetalles().removeIf(d ->
                d.getProducto() == null || d.getProducto().isBlank()
                        || d.getCantidad() == null || d.getCantidad() <= 0);

        if (pedido.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un producto.");
        }
        for (DetallePedido detalle : pedido.getDetalles()) {
            detalle.setPedido(pedido);
        }
        return repo.save(pedido);
    }

    /** Con open-in-view=false los detalles (LAZY) se inicializan dentro de la transacción. */
    @Transactional(readOnly = true)
    public List<Pedido> listar() {
        List<Pedido> pedidos = repo.findAll();
        pedidos.forEach(p -> Hibernate.initialize(p.getDetalles()));
        return pedidos;
    }
}
