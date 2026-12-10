package com.tiendavirtual.web;

import com.tiendavirtual.service.PedidoService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class PedidoController {

    private final PedidoService pedidos;
    private final UsuarioActual usuarioActual;

    public PedidoController(PedidoService pedidos, UsuarioActual usuarioActual) {
        this.pedidos = pedidos;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping("/pedidos")
    public String misCompras(Model model, Principal principal) {
        model.addAttribute("pedidos", pedidos.deComprador(usuarioActual.de(principal)));
        return "pedidos/lista";
    }

    @GetMapping("/pedidos/{id}")
    public String detalle(@PathVariable Long id, Model model, Principal principal) {
        model.addAttribute("pedido", pedidos.obtenerDe(id, usuarioActual.de(principal)));
        return "pedidos/detalle";
    }
}
