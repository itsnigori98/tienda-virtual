package com.tiendavirtual.web.dto;

import com.tiendavirtual.model.Condicion;
import com.tiendavirtual.model.Producto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class ProductoForm {

    @NotBlank(message = "Escribe un título")
    @Size(min = 5, max = 120, message = "El título debe tener entre 5 y 120 caracteres")
    private String titulo;

    @NotBlank(message = "Escribe una descripción")
    @Size(min = 20, max = 2000, message = "La descripción debe tener entre 20 y 2.000 caracteres")
    private String descripcion;

    @NotNull(message = "Escribe el precio")
    @DecimalMin(value = "1000", message = "El precio mínimo es $1.000")
    @DecimalMax(value = "999999999", message = "El precio es demasiado alto")
    private BigDecimal precio;

    @DecimalMin(value = "1000", message = "El precio anterior mínimo es $1.000")
    private BigDecimal precioAnterior;

    @NotNull(message = "Escribe las unidades disponibles")
    @Min(value = 0, message = "Las unidades no pueden ser negativas")
    @Max(value = 9999, message = "Máximo 9.999 unidades")
    private Integer stock;

    @NotNull(message = "Elige una categoría")
    private Long categoriaId;

    @NotNull(message = "Elige la condición")
    private Condicion condicion = Condicion.NUEVO;

    private boolean envioGratis;

    public static ProductoForm desde(Producto p) {
        ProductoForm f = new ProductoForm();
        f.titulo = p.getTitulo();
        f.descripcion = p.getDescripcion();
        f.precio = p.getPrecio();
        f.precioAnterior = p.getPrecioAnterior();
        f.stock = p.getStock();
        f.categoriaId = p.getCategoria().getId();
        f.condicion = p.getCondicion();
        f.envioGratis = p.isEnvioGratis();
        return f;
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public BigDecimal getPrecioAnterior() { return precioAnterior; }
    public void setPrecioAnterior(BigDecimal precioAnterior) { this.precioAnterior = precioAnterior; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
    public Condicion getCondicion() { return condicion; }
    public void setCondicion(Condicion condicion) { this.condicion = condicion; }
    public boolean isEnvioGratis() { return envioGratis; }
    public void setEnvioGratis(boolean envioGratis) { this.envioGratis = envioGratis; }
}
