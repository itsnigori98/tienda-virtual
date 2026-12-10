package com.tiendavirtual.web;

import com.tiendavirtual.model.Categoria;
import com.tiendavirtual.model.Usuario;
import com.tiendavirtual.service.Carrito;
import com.tiendavirtual.service.CatalogoService;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Datos que necesitan todas las páginas: menú de categorías, carrito y usuario actual. */
@ControllerAdvice(annotations = org.springframework.stereotype.Controller.class)
public class ModeloGlobal {

    private final CatalogoService catalogo;
    private final Carrito carrito;
    private final UsuarioActual usuarioActual;

    public ModeloGlobal(CatalogoService catalogo, Carrito carrito, UsuarioActual usuarioActual) {
        this.catalogo = catalogo;
        this.carrito = carrito;
        this.usuarioActual = usuarioActual;
    }

    @ModelAttribute("categoriasMenu")
    public List<Categoria> categoriasMenu() {
        return catalogo.categorias();
    }

    @ModelAttribute("carritoUnidades")
    public int carritoUnidades() {
        return carrito.getTotalUnidades();
    }

    @ModelAttribute("usuarioActual")
    public Usuario usuarioActual(Principal principal) {
        return usuarioActual.de(principal);
    }
}
