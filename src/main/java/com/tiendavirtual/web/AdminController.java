package com.tiendavirtual.web;

import com.tiendavirtual.service.AdminService;
import com.tiendavirtual.service.NegocioException;
import java.security.Principal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService admin;
    private final UsuarioActual usuarioActual;
    private final Iconos iconos;

    public AdminController(AdminService admin, UsuarioActual usuarioActual, Iconos iconos) {
        this.admin = admin;
        this.usuarioActual = usuarioActual;
        this.iconos = iconos;
    }

    @GetMapping
    public String panel(Model model) {
        model.addAttribute("resumen", admin.resumen());
        model.addAttribute("seccion", "panel");
        return "admin/panel";
    }

    @GetMapping("/usuarios")
    public String usuarios(Model model) {
        model.addAttribute("usuarios", admin.usuarios());
        model.addAttribute("roles", admin.roles());
        model.addAttribute("seccion", "usuarios");
        return "admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/estado")
    public String estadoUsuario(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
        return ejecutar(flash, "/admin/usuarios", "Actualizaste el estado del usuario.",
                () -> admin.cambiarEstadoUsuario(id, usuarioActual.de(principal)));
    }

    @PostMapping("/usuarios/{id}/roles")
    public String rolesUsuario(@PathVariable Long id, @RequestParam(required = false) List<Long> roles,
                               Principal principal, RedirectAttributes flash) {
        return ejecutar(flash, "/admin/usuarios", "Actualizaste los roles del usuario.",
                () -> admin.asignarRoles(id, roles, usuarioActual.de(principal)));
    }

    @GetMapping("/roles")
    public String roles(Model model) {
        model.addAttribute("roles", admin.roles());
        model.addAttribute("permisos", admin.permisos());
        model.addAttribute("seccion", "roles");
        return "admin/roles";
    }

    @PostMapping("/roles")
    public String crearRol(@RequestParam String nombre, @RequestParam(required = false) String descripcion,
                           RedirectAttributes flash) {
        return ejecutar(flash, "/admin/roles", "Creaste el rol.", () -> admin.crearRol(nombre, descripcion));
    }

    @PostMapping("/roles/{id}/permisos")
    public String permisosRol(@PathVariable Long id, @RequestParam(required = false) List<Long> permisos,
                              RedirectAttributes flash) {
        return ejecutar(flash, "/admin/roles", "Guardaste los permisos del rol.",
                () -> admin.asignarPermisos(id, permisos));
    }

    @GetMapping("/categorias")
    public String categorias(Model model) {
        model.addAttribute("categorias", admin.categorias());
        model.addAttribute("iconosDisponibles", iconos.getCategorias());
        model.addAttribute("seccion", "categorias");
        return "admin/categorias";
    }

    @PostMapping("/categorias")
    public String crearCategoria(@RequestParam String nombre, @RequestParam String icono, @RequestParam String color,
                                 RedirectAttributes flash) {
        return ejecutar(flash, "/admin/categorias", "Creaste la categoría.",
                () -> admin.crearCategoria(nombre, icono, color));
    }

    private String ejecutar(RedirectAttributes flash, String destino, String mensaje, Runnable accion) {
        try {
            accion.run();
            flash.addFlashAttribute("exito", mensaje);
        } catch (NegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + destino;
    }
}
