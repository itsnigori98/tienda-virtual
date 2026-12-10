package com.tiendavirtual.config;

import com.tiendavirtual.model.Usuario;
import com.tiendavirtual.repository.UsuarioRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Carga el usuario por correo y le da como autoridades sus roles y los permisos de esos roles. */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarios;

    public UsuarioDetailsService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        Usuario u = usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        List<GrantedAuthority> autoridades = new ArrayList<>();
        u.getRoles().forEach(rol -> {
            autoridades.add(new SimpleGrantedAuthority(rol.getNombre()));
            rol.getPermisos().forEach(p -> autoridades.add(new SimpleGrantedAuthority(p.getNombre())));
        });
        return User.withUsername(u.getEmail())
                .password(u.getPassword())
                .authorities(autoridades)
                .disabled(!u.isActivo())
                .build();
    }
}
