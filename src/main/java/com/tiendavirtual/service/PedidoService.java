package com.tiendavirtual.service;

import com.tiendavirtual.model.Pedido;
import com.tiendavirtual.model.Producto;
import com.tiendavirtual.model.Usuario;
import com.tiendavirtual.repository.PedidoRepository;
import com.tiendavirtual.repository.ProductoRepository;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoService {

    private final PedidoRepository pedidos;
    private final ProductoRepository productos;

    public PedidoService(PedidoRepository pedidos, ProductoRepository productos) {
        this.pedidos = pedidos;
        this.productos = productos;
    }

    /**
     * Convierte el carrito en un pedido: valida el stock de cada producto, lo descuenta
     * y registra las unidades vendidas. Si algo falla no se guarda nada.
     */
    @Transactional
    public Pedido confirmar(Usuario comprador, Carrito carrito, String direccion) {
        if (carrito.isVacio()) {
            throw new NegocioException("Tu carrito está vacío");
        }
        if (direccion == null || direccion.trim().length() < 8) {
            throw new NegocioException("Escribe una dirección de envío completa");
        }
        Pedido pedido = new Pedido(comprador, direccion.trim());
        for (Map.Entry<Long, Integer> e : carrito.getItems().entrySet()) {
            Producto p = productos.findById(e.getKey())
                    .orElseThrow(() -> new NegocioException("Un producto de tu carrito ya no existe"));
            int cantidad = e.getValue();
            if (p.getVendedor().getId().equals(comprador.getId())) {
                throw new NegocioException("No puedes comprar tu propio producto: " + p.getTitulo());
            }
            if (!p.isDisponible() || cantidad > p.getStock()) {
                throw new NegocioException("No hay unidades suficientes de \"" + p.getTitulo() + "\"");
            }
            p.setStock(p.getStock() - cantidad);
            p.setVendidos(p.getVendidos() + cantidad);
            pedido.agregarItem(p, cantidad);
        }
        Pedido guardado = pedidos.save(pedido);
        carrito.vaciar();
        return guardado;
    }

    @Transactional(readOnly = true)
    public List<Pedido> deComprador(Usuario comprador) {
        return pedidos.findByCompradorOrderByFechaDesc(comprador);
    }

    @Transactional(readOnly = true)
    public Pedido obtenerDe(Long id, Usuario comprador) {
        Pedido p = pedidos.findById(id).orElseThrow(() -> new NoEncontradoException("El pedido no existe"));
        if (!p.getComprador().getId().equals(comprador.getId())) {
            throw new NoEncontradoException("El pedido no existe");
        }
        return p;
    }
}
