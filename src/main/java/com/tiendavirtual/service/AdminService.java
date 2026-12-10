package com.tiendavirtual.service;

import com.tiendavirtual.model.*;
import com.tiendavirtual.repository.*;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Operaciones del panel de administración. */
@Service
@Transactional
public class AdminService {

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PermisoRepository permisos;
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    private final PedidoRepository pedidos;

    public AdminService(UsuarioRepository usuarios, RolRepository roles, PermisoRepository permisos,
                        CategoriaRepository categorias, ProductoRepository productos, PedidoRepository pedidos) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.permisos = permisos;
        this.categorias = categorias;
        this.productos = productos;
        this.pedidos = pedidos;
    }

    @Transactional(readOnly = true)
    public Resumen resumen() {
        return new Resumen(usuarios.count(), productos.countByEstado(EstadoProducto.ACTIVO),
                pedidos.count(), pedidos.totalVendido(), pedidos.findTop6ByOrderByFechaDesc());
    }

    public record Resumen(long usuarios, long productosActivos, long pedidos, BigDecimal ventas,
                          List<Pedido> ultimosPedidos) {
    }

    @Transactional(readOnly = true)
    public List<Usuario> usuarios() {
        return usuarios.findAllByOrderByFechaRegistroDesc();
    }

    public void cambiarEstadoUsuario(Long id, Usuario actual) {
        Usuario u = usuarios.findById(id).orElseThrow(() -> new NoEncontradoException("El usuario no existe"));
        if (u.getId().equals(actual.getId())) {
            throw new NegocioException("No puedes desactivar tu propia cuenta");
        }
        u.setEstado(u.isActivo() ? EstadoUsuario.INACTIVO : EstadoUsuario.ACTIVO);
    }

    public void asignarRoles(Long usuarioId, List<Long> rolIds, Usuario actual) {
        Usuario u = usuarios.findById(usuarioId).orElseThrow(() -> new NoEncontradoException("El usuario no existe"));
        Set<Rol> nuevos = new HashSet<>(roles.findAllById(rolIds == null ? List.of() : rolIds));
        if (nuevos.isEmpty()) {
            throw new NegocioException("El usuario debe tener al menos un rol");
        }
        boolean quitaAdminPropio = u.getId().equals(actual.getId())
                && nuevos.stream().noneMatch(r -> r.getNombre().equals(UsuarioService.ROL_ADMIN));
        if (quitaAdminPropio) {
            throw new NegocioException("No puedes quitarte el rol de administrador");
        }
        u.setRoles(nuevos);
    }

    @Transactional(readOnly = true)
    public List<Rol> roles() {
        return roles.findAll();
    }

    @Transactional(readOnly = true)
    public List<Permiso> permisos() {
        return permisos.findAll();
    }

    public Rol crearRol(String nombre, String descripcion) {
        String limpio = nombre == null ? "" : nombre.trim().toUpperCase().replaceAll("\\s+", "_");
        if (limpio.isEmpty()) {
            throw new NegocioException("Escribe el nombre del rol");
        }
        String completo = limpio.startsWith("ROLE_") ? limpio : "ROLE_" + limpio;
        if (roles.findByNombre(completo).isPresent()) {
            throw new NegocioException("Ya existe el rol " + completo);
        }
        return roles.save(new Rol(completo, descripcion));
    }

    public void asignarPermisos(Long rolId, List<Long> permisoIds) {
        Rol r = roles.findById(rolId).orElseThrow(() -> new NoEncontradoException("El rol no existe"));
        r.setPermisos(new HashSet<>(permisos.findAllById(permisoIds == null ? List.of() : permisoIds)));
    }

    @Transactional(readOnly = true)
    public List<Categoria> categorias() {
        return categorias.findAllByOrderByNombreAsc();
    }

    public Categoria crearCategoria(String nombre, String icono, String color) {
        String limpio = nombre == null ? "" : nombre.trim();
        if (limpio.length() < 3) {
            throw new NegocioException("El nombre de la categoría debe tener al menos 3 caracteres");
        }
        if (categorias.existsByNombreIgnoreCase(limpio)) {
            throw new NegocioException("Ya existe esa categoría");
        }
        String colorValido = color != null && color.matches("#[0-9a-fA-F]{6}") ? color : "#4F46E5";
        return categorias.save(new Categoria(limpio, slug(limpio), icono == null ? "tag" : icono, colorValido));
    }

    static String slug(String texto) {
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }
}
