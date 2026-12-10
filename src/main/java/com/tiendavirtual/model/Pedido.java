package com.tiendavirtual.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Usuario comprador;

    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPedido estado = EstadoPedido.CONFIRMADO;

    @Column(nullable = false, precision = 14, scale = 0)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(nullable = false, length = 200)
    private String direccionEnvio;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<PedidoItem> items = new ArrayList<>();

    protected Pedido() {
    }

    public Pedido(Usuario comprador, String direccionEnvio) {
        this.comprador = comprador;
        this.direccionEnvio = direccionEnvio;
    }

    public void agregarItem(Producto producto, int cantidad) {
        PedidoItem item = new PedidoItem(this, producto, cantidad, producto.getPrecio());
        items.add(item);
        total = total.add(item.getSubtotal());
    }

    /** Código legible del pedido, por ejemplo TV-000012. */
    public String getCodigo() {
        return String.format("TV-%06d", id);
    }

    public int getUnidades() {
        return items.stream().mapToInt(PedidoItem::getCantidad).sum();
    }

    public Long getId() { return id; }
    public Usuario getComprador() { return comprador; }
    public LocalDateTime getFecha() { return fecha; }
    public EstadoPedido getEstado() { return estado; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }
    public BigDecimal getTotal() { return total; }
    public String getDireccionEnvio() { return direccionEnvio; }
    public List<PedidoItem> getItems() { return items; }
}
