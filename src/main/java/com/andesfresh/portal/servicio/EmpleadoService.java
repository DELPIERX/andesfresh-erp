package com.andesfresh.portal.servicio;

import com.andesfresh.portal.modelo.Empleado;
import com.andesfresh.portal.repositorio.EmpleadoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmpleadoService {

    private final EmpleadoRepository repo;

    public EmpleadoService(EmpleadoRepository repo) {
        this.repo = repo;
    }

    public List<Empleado> listar() {
        return repo.findAll(Sort.by("id"));
    }

    public Optional<Empleado> buscarPorId(Long id) {
        return repo.findById(id);
    }

    public Empleado guardar(Empleado empleado) {
        return repo.save(empleado);
    }

    public void eliminar(Long id) {
        repo.deleteById(id);
    }

    public long contar() {
        return repo.count();
    }
}
