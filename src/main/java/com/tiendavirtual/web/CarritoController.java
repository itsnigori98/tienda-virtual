package com.tiendavirtual.web;

import com.tiendavirtual.model.Pedido;
import com.tiendavirtual.service.*;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/carrito")
public class CarritoController {

    private final Carrito carrito;
    private final CarritoService carritoService;
    private final PedidoService pedidoService;
    private final UsuarioActual usuarioActual;

    public CarritoController(Carrito carrito, CarritoService carritoService, PedidoService pedidoService,
                             UsuarioActual usuarioActual) {
        this.carrito = carrito;
        this.carritoService = carritoService;
        this.pedidoService = pedidoService;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping
    public String ver(Model model) {
        cargarResumen(model);
        return "carrito/carrito";
    }

    @PostMapping("/agregar")
    public String agregar(@RequestParam Long productoId, @RequestParam(defaultValue = "1") int cantidad,
                          @RequestParam(defaultValue = "false") boolean comprarAhora, RedirectAttributes flash) {
        try {
            carritoService.agregar(carrito, productoId, cantidad);
        } catch (NegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/productos/" + productoId;
        }
        if (comprarAhora) {
            return "redirect:/carrito/checkout";
        }
        flash.addFlashAttribute("exito", "Agregaste el producto a tu carrito.");
        return "redirect:/carrito";
    }

    @PostMapping("/actualizar")
    public String actualizar(@RequestParam Long productoId, @RequestParam int cantidad, RedirectAttributes flash) {
        List<LineaCarrito> lineas = carritoService.lineas(carrito);
        lineas.stream().filter(l -> l.producto().getId().equals(productoId)).findFirst().ifPresent(l -> {
            int maximo = l.producto().getStock();
            if (cantidad > maximo) {
                flash.addFlashAttribute("error", "Solo hay " + maximo + " unidades disponibles");
                carrito.actualizar(productoId, maximo);
            } else {
                carrito.actualizar(productoId, cantidad);
            }
        });
        return "redirect:/carrito";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Long productoId) {
        carrito.eliminar(productoId);
        return "redirect:/carrito";
    }

    @GetMapping("/checkout")
    public String checkout(Model model, Principal principal) {
        if (carrito.isVacio()) {
            return "redirect:/carrito";
        }
        cargarResumen(model);
        var u = usuarioActual.de(principal);
        model.addAttribute("direccion", u != null && u.getCiudad() != null ? u.getCiudad() + ", " : "");
        return "carrito/checkout";
    }

    @PostMapping("/confirmar")
    public String confirmar(@RequestParam String direccion, Principal principal, RedirectAttributes flash) {
        try {
            Pedido pedido = pedidoService.confirmar(usuarioActual.de(principal), carrito, direccion);
            flash.addFlashAttribute("pedidoNuevo", true);
            return "redirect:/pedidos/" + pedido.getId();
        } catch (NegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/carrito/checkout";
        }
    }

    private void cargarResumen(Model model) {
        List<LineaCarrito> lineas = carritoService.lineas(carrito);
        BigDecimal subtotal = carritoService.subtotal(lineas);
        BigDecimal envio = carritoService.envio(lineas);
        model.addAttribute("lineas", lineas);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("envio", envio);
        model.addAttribute("total", subtotal.add(envio));
        model.addAttribute("envioGratisDesde", CarritoService.ENVIO_GRATIS_DESDE);
        model.addAttribute("faltaEnvioGratis", CarritoService.ENVIO_GRATIS_DESDE.subtract(subtotal));
    }
}
