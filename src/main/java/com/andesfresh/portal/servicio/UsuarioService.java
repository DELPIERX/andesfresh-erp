package com.andesfresh.portal.servicio;

import com.andesfresh.portal.modelo.Rol;
import com.andesfresh.portal.modelo.Usuario;
import com.andesfresh.portal.repositorio.RolRepository;
import com.andesfresh.portal.repositorio.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepo;
    private final RolRepository rolRepo;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarioRepo, RolRepository rolRepo,
                          PasswordEncoder encoder) {
        this.usuarioRepo = usuarioRepo;
        this.rolRepo = rolRepo;
        this.encoder = encoder;
    }

    /**
     * Registro público: siempre crea un VENDEDOR.
     * Reglas: usuario único y contraseña de al menos 8 caracteres.
     */
    public void registrar(String username, String clave) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("El usuario es obligatorio.");
        }
        String usuario = username.trim();
        if (usuarioRepo.existsByUsername(usuario)) {
            throw new IllegalArgumentException("El usuario ya existe.");
        }
        if (clave == null || clave.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres.");
        }
        Rol vendedor = rolRepo.findByNombre("VENDEDOR").orElseThrow();
        Usuario u = new Usuario(usuario, encoder.encode(clave));
        u.getRoles().add(vendedor);
        usuarioRepo.save(u);
    }

    public List<Usuario> listar() {
        return usuarioRepo.findAll();
    }
}
