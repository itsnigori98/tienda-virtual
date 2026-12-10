package com.tiendavirtual.service;

import com.tiendavirtual.model.Usuario;
import com.tiendavirtual.repository.RolRepository;
import com.tiendavirtual.repository.UsuarioRepository;
import com.tiendavirtual.web.dto.RegistroForm;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    public static final String ROL_USUARIO = "ROLE_USUARIO";
    public static final String ROL_ADMIN = "ROLE_ADMIN";

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, RolRepository roles, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.encoder = encoder;
    }

    @Transactional
    public Usuario registrar(RegistroForm f) {
        if (!f.getPassword().equals(f.getConfirmacion())) {
            throw new NegocioException("Las contraseñas no coinciden");
        }
        String email = f.getEmail().trim().toLowerCase();
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new NegocioException("Ya existe una cuenta con ese correo");
        }
        Usuario u = new Usuario(f.getNombre().trim(), email, encoder.encode(f.getPassword()),
                f.getCiudad() == null || f.getCiudad().isBlank() ? null : f.getCiudad().trim());
        u.getRoles().add(roles.findByNombre(ROL_USUARIO)
                .orElseThrow(() -> new IllegalStateException("Falta el rol " + ROL_USUARIO)));
        return usuarios.save(u);
    }

    @Transactional(readOnly = true)
    public Usuario porEmail(String email) {
        return usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NoEncontradoException("El usuario no existe"));
    }
}
