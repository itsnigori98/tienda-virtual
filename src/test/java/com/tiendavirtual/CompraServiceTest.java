package com.tiendavirtual;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tiendavirtual.model.Pedido;
import com.tiendavirtual.model.Producto;
import com.tiendavirtual.model.Usuario;
import com.tiendavirtual.repository.ProductoRepository;
import com.tiendavirtual.service.Carrito;
import com.tiendavirtual.service.CarritoService;
import com.tiendavirtual.service.NegocioException;
import com.tiendavirtual.service.PedidoService;
import com.tiendavirtual.service.UsuarioService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CompraServiceTest {

    @Autowired private PedidoService pedidos;
    @Autowired private CarritoService carritoService;
    @Autowired private UsuarioService usuarios;
    @Autowired private ProductoRepository productos;

    @Test
    void confirmarUnPedidoDescuentaElStockYVaciaElCarrito() {
        Usuario comprador = usuarios.porEmail("carlos@correo.com");
        Producto antes = productos.findById(1L).orElseThrow();
        int stockInicial = antes.getStock();

        Carrito carrito = new Carrito();
        carrito.agregar(1L, 2);
        Pedido pedido = pedidos.confirmar(comprador, carrito, "Cali, barrio El Ingenio, calle 10 # 20-30");

        assertThat(pedido.getUnidades()).isEqualTo(2);
        assertThat(pedido.getTotal()).isEqualByComparingTo(antes.getPrecio().multiply(BigDecimal.valueOf(2)));
        assertThat(productos.findById(1L).orElseThrow().getStock()).isEqualTo(stockInicial - 2);
        assertThat(carrito.isVacio()).isTrue();
    }

    @Test
    void noSePuedeComprarMasQueElStockDisponible() {
        Usuario comprador = usuarios.porEmail("carlos@correo.com");
        Carrito carrito = new Carrito();
        carrito.agregar(1L, 10_000);

        assertThatThrownBy(() -> pedidos.confirmar(comprador, carrito, "Cali, calle 5 # 10-20"))
                .isInstanceOf(NegocioException.class);
    }

    @Test
    void elEnvioEsGratisDesdeElMontoMinimo() {
        Carrito carrito = new Carrito();
        carrito.agregar(1L, 1);
        var lineas = carritoService.lineas(carrito);
        assertThat(carritoService.subtotal(lineas)).isGreaterThan(CarritoService.ENVIO_GRATIS_DESDE);
        assertThat(carritoService.envio(lineas)).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
