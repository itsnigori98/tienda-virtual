package com.tiendavirtual.service;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

/** Carrito de compras guardado en la sesión: id del producto y cantidad. */
@Component
@SessionScope
public class Carrito implements Serializable {

    private final Map<Long, Integer> items = new LinkedHashMap<>();

    public void agregar(Long productoId, int cantidad) {
        items.merge(productoId, cantidad, Integer::sum);
    }

    public void actualizar(Long productoId, int cantidad) {
        if (cantidad <= 0) {
            items.remove(productoId);
        } else {
            items.put(productoId, cantidad);
        }
    }

    public void eliminar(Long productoId) {
        items.remove(productoId);
    }

    public void vaciar() {
        items.clear();
    }

    public int cantidadDe(Long productoId) {
        return items.getOrDefault(productoId, 0);
    }

    public int getTotalUnidades() {
        return items.values().stream().mapToInt(Integer::intValue).sum();
    }

    public boolean isVacio() {
        return items.isEmpty();
    }

    public Map<Long, Integer> getItems() {
        return Collections.unmodifiableMap(items);
    }
}
