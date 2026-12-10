package com.tiendavirtual.model;

import jakarta.persistence.*;

@Entity
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String nombre;

    @Column(nullable = false, unique = true, length = 60)
    private String slug;

    /** Clave del ícono que se dibuja en la interfaz (laptop, phone, home...). */
    @Column(nullable = false, length = 30)
    private String icono;

    /** Color de acento en formato hexadecimal, usado en las tarjetas. */
    @Column(nullable = false, length = 7)
    private String color;

    protected Categoria() {
    }

    public Categoria(String nombre, String slug, String icono, String color) {
        this.nombre = nombre;
        this.slug = slug;
        this.icono = icono;
        this.color = color;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getIcono() { return icono; }
    public void setIcono(String icono) { this.icono = icono; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
}
