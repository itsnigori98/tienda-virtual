package com.tiendavirtual.repository;

import com.tiendavirtual.model.Condicion;
import com.tiendavirtual.model.EstadoProducto;
import com.tiendavirtual.model.Producto;
import com.tiendavirtual.model.Usuario;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    @Query("""
            select p from Producto p
            where p.estado = :estado
              and (:categoriaId is null or p.categoria.id = :categoriaId)
              and (:condicion is null or p.condicion = :condicion)
              and (:min is null or p.precio >= :min)
              and (:max is null or p.precio <= :max)
              and (:q is null
                   or lower(p.titulo) like lower(concat('%', :q, '%'))
                   or lower(p.descripcion) like lower(concat('%', :q, '%')))
            """)
    Page<Producto> buscar(@Param("estado") EstadoProducto estado,
                          @Param("q") String q,
                          @Param("categoriaId") Long categoriaId,
                          @Param("condicion") Condicion condicion,
                          @Param("min") BigDecimal min,
                          @Param("max") BigDecimal max,
                          Pageable pageable);

    List<Producto> findTop8ByEstadoOrderByFechaPublicacionDesc(EstadoProducto estado);

    List<Producto> findTop4ByEstadoAndPrecioAnteriorIsNotNullOrderByVendidosDesc(EstadoProducto estado);

    List<Producto> findTop4ByCategoriaIdAndIdNotAndEstadoOrderByVendidosDesc(Long categoriaId, Long id, EstadoProducto estado);

    List<Producto> findByVendedorOrderByFechaPublicacionDesc(Usuario vendedor);

    long countByEstado(EstadoProducto estado);

    long countByCategoriaIdAndEstado(Long categoriaId, EstadoProducto estado);
}
