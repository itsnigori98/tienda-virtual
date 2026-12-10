package com.tiendavirtual.service;

import com.tiendavirtual.model.Producto;
import com.tiendavirtual.repository.ProductoRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CarritoService {

    /** Compras desde este valor tienen envío gratis. */
    public static final BigDecimal ENVIO_GRATIS_DESDE = new BigDecimal("150000");
    public static final BigDecimal COSTO_ENVIO = new BigDecimal("12900");

    private final ProductoRepository productos;

    public CarritoService(ProductoRepository productos) {
        this.productos = productos;
    }

    public void agregar(Carrito carrito, Long productoId, int cantidad) {
        Producto p = productos.findById(productoId)
                .orElseThrow(() -> new NoEncontradoException("El producto no existe"));
        if (!p.isDisponible()) {
            throw new NegocioException("Este producto no está disponible");
        }
        int total = carrito.cantidadDe(productoId) + Math.max(1, cantidad);
        if (total > p.getStock()) {
            throw new NegocioException("Solo hay " + p.getStock() + " unidades disponibles");
        }
        carrito.agregar(productoId, Math.max(1, cantidad));
    }

    public List<LineaCarrito> lineas(Carrito carrito) {
        List<LineaCarrito> lineas = new ArrayList<>();
        for (Map.Entry<Long, Integer> e : carrito.getItems().entrySet()) {
            productos.findById(e.getKey()).ifPresent(p -> lineas.add(new LineaCarrito(p, e.getValue())));
        }
        return lineas;
    }

    public BigDecimal subtotal(List<LineaCarrito> lineas) {
        return lineas.stream().map(LineaCarrito::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal envio(List<LineaCarrito> lineas) {
        if (lineas.isEmpty()) {
            return BigDecimal.ZERO;
        }
        boolean todoGratis = lineas.stream().allMatch(l -> l.producto().isEnvioGratis());
        return (todoGratis || subtotal(lineas).compareTo(ENVIO_GRATIS_DESDE) >= 0) ? BigDecimal.ZERO : COSTO_ENVIO;
    }
}
