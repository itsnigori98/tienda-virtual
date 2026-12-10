package com.tiendavirtual.web;

import com.tiendavirtual.model.Usuario;
import com.tiendavirtual.repository.UsuarioRepository;
import java.security.Principal;
import org.springframework.stereotype.Component;

/** Obtiene la entidad del usuario que inició sesión. */
@Component
public class UsuarioActual {

    private final UsuarioRepository usuarios;

    public UsuarioActual(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public Usuario de(Principal principal) {
        if (principal == null) {
            return null;
        }
        return usuarios.findByEmailIgnoreCase(principal.getName()).orElse(null);
    }
}
