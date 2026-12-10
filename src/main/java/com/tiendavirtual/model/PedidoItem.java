package com.tiendavirtual.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class PedidoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Pedido pedido;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private Producto producto;

    @Column(nullable = false)
    private int cantidad;

    /** Precio al momento de la compra, para que el historial no cambie si el producto cambia de precio. */
    @Column(nullable = false, precision = 14, scale = 0)
    private BigDecimal precioUnitario;

    protected PedidoItem() {
    }

    PedidoItem(Pedido pedido, Producto producto, int cantidad, BigDecimal precioUnitario) {
        this.pedido = pedido;
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    public Long getId() { return id; }
    public Pedido getPedido() { return pedido; }
    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
}
