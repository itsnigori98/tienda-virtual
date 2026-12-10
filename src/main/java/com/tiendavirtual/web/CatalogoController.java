package com.tiendavirtual.web;

import com.tiendavirtual.model.Categoria;
import com.tiendavirtual.model.Condicion;
import com.tiendavirtual.model.Producto;
import com.tiendavirtual.model.Usuario;
import com.tiendavirtual.service.Carrito;
import com.tiendavirtual.service.CatalogoService;
import com.tiendavirtual.service.NegocioException;
import com.tiendavirtual.web.dto.FiltroBusqueda;
import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CatalogoController {

    private final CatalogoService catalogo;
    private final UsuarioActual usuarioActual;
    private final Carrito carrito;

    public CatalogoController(CatalogoService catalogo, UsuarioActual usuarioActual, Carrito carrito) {
        this.catalogo = catalogo;
        this.usuarioActual = usuarioActual;
        this.carrito = carrito;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        Map<Categoria, Long> conteo = new LinkedHashMap<>();
        catalogo.categorias().forEach(c -> conteo.put(c, catalogo.productosEnCategoria(c)));
        model.addAttribute("categoriasConteo", conteo);
        model.addAttribute("ofertas", catalogo.ofertas());
        model.addAttribute("recientes", catalogo.recientes());
        return "index";
    }

    @GetMapping("/productos")
    public String lista(@ModelAttribute("filtro") FiltroBusqueda filtro, Model model) {
        Page<Producto> pagina = catalogo.buscar(filtro);
        model.addAttribute("pagina", pagina);
        model.addAttribute("condiciones", Condicion.values());
        catalogo.categorias().stream()
                .filter(c -> c.getSlug().equals(filtro.getCategoria()))
                .findFirst()
                .ifPresent(c -> model.addAttribute("categoriaActual", c));
        return "productos/lista";
    }

    @GetMapping("/productos/{id}")
    public String detalle(@PathVariable Long id, Model model, Principal principal) {
        Producto p = catalogo.obtener(id);
        Usuario u = usuarioActual.de(principal);
        model.addAttribute("producto", p);
        model.addAttribute("relacionados", catalogo.relacionados(p));
        model.addAttribute("esPropio", u != null && p.getVendedor().getId().equals(u.getId()));
        model.addAttribute("enCarrito", carrito.cantidadDe(p.getId()));
        return "productos/detalle";
    }

    @PostMapping("/productos/{id}/preguntas")
    public String preguntar(@PathVariable Long id, @RequestParam String texto, Principal principal,
                            RedirectAttributes flash) {
        try {
            catalogo.preguntar(id, usuarioActual.de(principal), texto);
            flash.addFlashAttribute("exito", "Tu pregunta se publicó. El vendedor la responderá pronto.");
        } catch (NegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos/" + id + "#preguntas";
    }
}
