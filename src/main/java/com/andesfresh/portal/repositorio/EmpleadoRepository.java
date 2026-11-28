package com.andesfresh.portal.repositorio;

import com.andesfresh.portal.modelo.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {
}
