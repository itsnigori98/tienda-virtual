package com.tiendavirtual.web;

import com.tiendavirtual.model.Condicion;
import com.tiendavirtual.model.Producto;
import com.tiendavirtual.model.Usuario;
import com.tiendavirtual.service.CatalogoService;
import com.tiendavirtual.service.NegocioException;
import com.tiendavirtual.service.PublicacionService;
import com.tiendavirtual.web.dto.ProductoForm;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/vender")
public class VenderController {

    private final PublicacionService publicaciones;
    private final CatalogoService catalogo;
    private final UsuarioActual usuarioActual;

    public VenderController(PublicacionService publicaciones, CatalogoService catalogo, UsuarioActual usuarioActual) {
        this.publicaciones = publicaciones;
        this.catalogo = catalogo;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping
    public String panel(Model model, Principal principal) {
        Usuario u = usuarioActual.de(principal);
        var mias = publicaciones.publicacionesDe(u);
        var ventas = publicaciones.ventasDe(u);
        model.addAttribute("publicaciones", mias);
        model.addAttribute("pendientes", publicaciones.preguntasPendientes(u));
        model.addAttribute("ventas", ventas);
        model.addAttribute("ingresos", ventas.stream().map(i -> i.getSubtotal()).reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("activas", mias.stream().filter(Producto::isDisponible).count());
        return "vender/panel";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new ProductoForm());
        return formulario(model, null);
    }

    @PostMapping("/nuevo")
    public String crear(@Valid @ModelAttribute("form") ProductoForm form, BindingResult errores,
                        Model model, Principal principal, RedirectAttributes flash) {
        if (errores.hasErrors()) {
            return formulario(model, null);
        }
        try {
            Producto p = publicaciones.crear(usuarioActual.de(principal), form);
            flash.addFlashAttribute("exito", "Tu publicación ya está en la tienda.");
            return "redirect:/productos/" + p.getId();
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            return formulario(model, null);
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, Principal principal) {
        Producto p = publicaciones.propia(id, usuarioActual.de(principal));
        model.addAttribute("form", ProductoForm.desde(p));
        return formulario(model, p);
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") ProductoForm form,
                             BindingResult errores, Model model, Principal principal, RedirectAttributes flash) {
        Usuario u = usuarioActual.de(principal);
        if (errores.hasErrors()) {
            return formulario(model, publicaciones.propia(id, u));
        }
        try {
            publicaciones.actualizar(id, u, form);
            flash.addFlashAttribute("exito", "Guardaste los cambios de tu publicación.");
            return "redirect:/vender";
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            return formulario(model, publicaciones.propia(id, u));
        }
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
        publicaciones.cambiarEstado(id, usuarioActual.de(principal));
        flash.addFlashAttribute("exito", "Actualizaste el estado de la publicación.");
        return "redirect:/vender";
    }

    @PostMapping("/preguntas/{id}/responder")
    public String responder(@PathVariable Long id, @RequestParam String respuesta, Principal principal,
                            RedirectAttributes flash) {
        try {
            publicaciones.responder(id, usuarioActual.de(principal), respuesta);
            flash.addFlashAttribute("exito", "Respondiste la pregunta.");
        } catch (NegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/vender#preguntas";
    }

    private String formulario(Model model, Producto existente) {
        model.addAttribute("producto", existente);
        model.addAttribute("categorias", catalogo.categorias());
        model.addAttribute("condiciones", Condicion.values());
        return "vender/formulario";
    }
}
