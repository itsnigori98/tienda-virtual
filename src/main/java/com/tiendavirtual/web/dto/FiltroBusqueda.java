package com.tiendavirtual.web.dto;

import com.tiendavirtual.model.Condicion;
import java.math.BigDecimal;

/** Parámetros de búsqueda del catálogo. Todos son opcionales. */
public class FiltroBusqueda {

    private String q;
    private String categoria;
    private Condicion condicion;
    private BigDecimal min;
    private BigDecimal max;
    private String orden = "relevancia";
    private int pagina = 0;

    public String getQ() { return q; }
    public void setQ(String q) { this.q = q; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public Condicion getCondicion() { return condicion; }
    public void setCondicion(Condicion condicion) { this.condicion = condicion; }
    public BigDecimal getMin() { return min; }
    public void setMin(BigDecimal min) { this.min = min; }
    public BigDecimal getMax() { return max; }
    public void setMax(BigDecimal max) { this.max = max; }
    public String getOrden() { return orden; }
    public void setOrden(String orden) { this.orden = orden; }
    public int getPagina() { return pagina; }
    public void setPagina(int pagina) { this.pagina = Math.max(0, pagina); }

    public boolean tieneFiltros() {
        return (q != null && !q.isBlank()) || categoria != null || condicion != null || min != null || max != null;
    }
}
