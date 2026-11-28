package com.andesfresh.portal.repositorio;

import com.andesfresh.portal.modelo.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
}
