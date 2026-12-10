package com.tiendavirtual.repository;

import com.tiendavirtual.model.Pedido;
import com.tiendavirtual.model.PedidoItem;
import com.tiendavirtual.model.Usuario;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByCompradorOrderByFechaDesc(Usuario comprador);

    List<Pedido> findTop6ByOrderByFechaDesc();

    @Query("select coalesce(sum(p.total), 0) from Pedido p")
    BigDecimal totalVendido();

    @Query("""
            select i from PedidoItem i
            where i.producto.vendedor = :vendedor
            order by i.pedido.fecha desc
            """)
    List<PedidoItem> ventasDe(@Param("vendedor") Usuario vendedor);
}
