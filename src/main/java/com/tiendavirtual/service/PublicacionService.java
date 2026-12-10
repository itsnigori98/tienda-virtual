package com.tiendavirtual.service;

import com.tiendavirtual.model.*;
import com.tiendavirtual.repository.CategoriaRepository;
import com.tiendavirtual.repository.PedidoRepository;
import com.tiendavirtual.repository.PreguntaRepository;
import com.tiendavirtual.repository.ProductoRepository;
import com.tiendavirtual.web.dto.ProductoForm;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Operaciones del vendedor sobre sus propias publicaciones. */
@Service
public class PublicacionService {

    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    private final PreguntaRepository preguntas;
    private final PedidoRepository pedidos;

    public PublicacionService(ProductoRepository productos, CategoriaRepository categorias,
                              PreguntaRepository preguntas, PedidoRepository pedidos) {
        this.productos = productos;
        this.categorias = categorias;
        this.preguntas = preguntas;
        this.pedidos = pedidos;
    }

    @Transactional
    public Producto crear(Usuario vendedor, ProductoForm form) {
        Producto p = new Producto();
        p.setVendedor(vendedor);
        aplicar(p, form);
        return productos.save(p);
    }

    @Transactional
    public Producto actualizar(Long id, Usuario vendedor, ProductoForm form) {
        Producto p = propia(id, vendedor);
        aplicar(p, form);
        return p;
    }

    private void aplicar(Producto p, ProductoForm f) {
        if (f.getPrecioAnterior() != null && f.getPrecioAnterior().compareTo(f.getPrecio()) <= 0) {
            throw new NegocioException("El precio anterior debe ser mayor que el precio actual");
        }
        Categoria c = categorias.findById(f.getCategoriaId())
                .orElseThrow(() -> new NegocioException("La categoría no existe"));
        p.setTitulo(f.getTitulo().trim());
        p.setDescripcion(f.getDescripcion().trim());
        p.setPrecio(f.getPrecio());
        p.setPrecioAnterior(f.getPrecioAnterior());
        p.setStock(f.getStock());
        p.setCategoria(c);
        p.setCondicion(f.getCondicion());
        p.setEnvioGratis(f.isEnvioGratis());
    }

    @Transactional
    public void cambiarEstado(Long id, Usuario vendedor) {
        Producto p = propia(id, vendedor);
        p.setEstado(p.getEstado() == EstadoProducto.ACTIVO ? EstadoProducto.PAUSADO : EstadoProducto.ACTIVO);
    }

    @Transactional
    public void responder(Long preguntaId, Usuario vendedor, String respuesta) {
        Pregunta q = preguntas.findById(preguntaId)
                .orElseThrow(() -> new NoEncontradoException("La pregunta no existe"));
        if (!q.getProducto().getVendedor().getId().equals(vendedor.getId())) {
            throw new NoEncontradoException("La pregunta no existe");
        }
        String limpio = respuesta == null ? "" : respuesta.trim();
        if (limpio.length() < 2 || limpio.length() > 500) {
            throw new NegocioException("La respuesta debe tener entre 2 y 500 caracteres");
        }
        q.setRespuesta(limpio);
    }

    @Transactional(readOnly = true)
    public Producto propia(Long id, Usuario vendedor) {
        Producto p = productos.findById(id).orElseThrow(() -> new NoEncontradoException("La publicación no existe"));
        if (!p.getVendedor().getId().equals(vendedor.getId())) {
            throw new NoEncontradoException("La publicación no existe");
        }
        return p;
    }

    @Transactional(readOnly = true)
    public List<Producto> publicacionesDe(Usuario vendedor) {
        return productos.findByVendedorOrderByFechaPublicacionDesc(vendedor);
    }

    @Transactional(readOnly = true)
    public List<Pregunta> preguntasPendientes(Usuario vendedor) {
        return preguntas.findByProductoVendedorAndRespuestaIsNullOrderByFechaDesc(vendedor);
    }

    @Transactional(readOnly = true)
    public List<PedidoItem> ventasDe(Usuario vendedor) {
        return pedidos.ventasDe(vendedor);
    }
}
