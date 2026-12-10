package com.tiendavirtual.service;

import com.tiendavirtual.model.Producto;
import java.math.BigDecimal;

public record LineaCarrito(Producto producto, int cantidad) {

    public BigDecimal subtotal() {
        return producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));
    }

    public boolean stockSuficiente() {
        return producto.isDisponible() && cantidad <= producto.getStock();
    }
}
