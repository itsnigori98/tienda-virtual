package com.tiendavirtual.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Publicación de un producto a la venta. */
@Entity
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false, length = 2000)
    private String descripcion;

    @Column(nullable = false, precision = 14, scale = 0)
    private BigDecimal precio;

    /** Precio antes del descuento; null si no hay oferta. */
    @Column(precision = 14, scale = 0)
    private BigDecimal precioAnterior;

    @Column(nullable = false)
    private int stock;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Condicion condicion = Condicion.NUEVO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoProducto estado = EstadoProducto.ACTIVO;

    private boolean envioGratis;

    @Column(nullable = false)
    private int vendidos;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private Categoria categoria;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private Usuario vendedor;

    @Column(nullable = false)
    private LocalDateTime fechaPublicacion = LocalDateTime.now();

    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fecha DESC")
    private List<Pregunta> preguntas = new ArrayList<>();

    public Producto() {
    }

    public boolean isDisponible() {
        return estado == EstadoProducto.ACTIVO && stock > 0;
    }

    /** Porcentaje de descuento frente al precio anterior, o 0 si no hay oferta. */
    public int getDescuento() {
        if (precioAnterior == null || precioAnterior.compareTo(precio) <= 0) {
            return 0;
        }
        return precioAnterior.subtract(precio)
                .multiply(BigDecimal.valueOf(100))
                .divide(precioAnterior, 0, java.math.RoundingMode.HALF_UP)
                .intValue();
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public BigDecimal getPrecioAnterior() { return precioAnterior; }
    public void setPrecioAnterior(BigDecimal precioAnterior) { this.precioAnterior = precioAnterior; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public Condicion getCondicion() { return condicion; }
    public void setCondicion(Condicion condicion) { this.condicion = condicion; }
    public EstadoProducto getEstado() { return estado; }
    public void setEstado(EstadoProducto estado) { this.estado = estado; }
    public boolean isEnvioGratis() { return envioGratis; }
    public void setEnvioGratis(boolean envioGratis) { this.envioGratis = envioGratis; }
    public int getVendidos() { return vendidos; }
    public void setVendidos(int vendidos) { this.vendidos = vendidos; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public Usuario getVendedor() { return vendedor; }
    public void setVendedor(Usuario vendedor) { this.vendedor = vendedor; }
    public LocalDateTime getFechaPublicacion() { return fechaPublicacion; }
    public void setFechaPublicacion(LocalDateTime fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }
    public List<Pregunta> getPreguntas() { return preguntas; }
}
