package com.tiendavirtual.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Pregunta pública de un comprador sobre un producto, con la respuesta del vendedor. */
@Entity
public class Pregunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Producto producto;

    @ManyToOne(optional = false)
    private Usuario autor;

    @Column(nullable = false, length = 500)
    private String texto;

    @Column(length = 500)
    private String respuesta;

    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    protected Pregunta() {
    }

    public Pregunta(Producto producto, Usuario autor, String texto) {
        this.producto = producto;
        this.autor = autor;
        this.texto = texto;
    }

    public Long getId() { return id; }
    public Producto getProducto() { return producto; }
    public Usuario getAutor() { return autor; }
    public String getTexto() { return texto; }
    public String getRespuesta() { return respuesta; }
    public void setRespuesta(String respuesta) { this.respuesta = respuesta; }
    public LocalDateTime getFecha() { return fecha; }
}
