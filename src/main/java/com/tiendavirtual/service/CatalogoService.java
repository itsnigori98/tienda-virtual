package com.tiendavirtual.service;

import com.tiendavirtual.model.*;
import com.tiendavirtual.repository.CategoriaRepository;
import com.tiendavirtual.repository.PreguntaRepository;
import com.tiendavirtual.repository.ProductoRepository;
import com.tiendavirtual.web.dto.FiltroBusqueda;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CatalogoService {

    public static final int TAMANO_PAGINA = 12;

    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    private final PreguntaRepository preguntas;

    public CatalogoService(ProductoRepository productos, CategoriaRepository categorias, PreguntaRepository preguntas) {
        this.productos = productos;
        this.categorias = categorias;
        this.preguntas = preguntas;
    }

    public Page<Producto> buscar(FiltroBusqueda f) {
        Long categoriaId = null;
        if (f.getCategoria() != null && !f.getCategoria().isBlank()) {
            categoriaId = categorias.findBySlug(f.getCategoria()).map(Categoria::getId).orElse(-1L);
        }
        String q = (f.getQ() == null || f.getQ().isBlank()) ? null : f.getQ().trim();
        PageRequest pagina = PageRequest.of(f.getPagina(), TAMANO_PAGINA, orden(f.getOrden()));
        return productos.buscar(EstadoProducto.ACTIVO, q, categoriaId, f.getCondicion(), f.getMin(), f.getMax(), pagina);
    }

    private Sort orden(String orden) {
        return switch (orden == null ? "" : orden) {
            case "precio_asc" -> Sort.by("precio").ascending();
            case "precio_desc" -> Sort.by("precio").descending();
            case "recientes" -> Sort.by("fechaPublicacion").descending();
            default -> Sort.by("vendidos").descending().and(Sort.by("fechaPublicacion").descending());
        };
    }

    public Producto obtener(Long id) {
        Producto p = productos.findById(id).orElseThrow(() -> new NoEncontradoException("El producto no existe"));
        p.getPreguntas().size(); // carga las preguntas antes de cerrar la transacción
        return p;
    }

    public List<Producto> recientes() {
        return productos.findTop8ByEstadoOrderByFechaPublicacionDesc(EstadoProducto.ACTIVO);
    }

    public List<Producto> ofertas() {
        return productos.findTop4ByEstadoAndPrecioAnteriorIsNotNullOrderByVendidosDesc(EstadoProducto.ACTIVO);
    }

    public List<Producto> relacionados(Producto p) {
        return productos.findTop4ByCategoriaIdAndIdNotAndEstadoOrderByVendidosDesc(
                p.getCategoria().getId(), p.getId(), EstadoProducto.ACTIVO);
    }

    public List<Categoria> categorias() {
        return categorias.findAllByOrderByNombreAsc();
    }

    public long productosEnCategoria(Categoria c) {
        return productos.countByCategoriaIdAndEstado(c.getId(), EstadoProducto.ACTIVO);
    }

    @Transactional
    public void preguntar(Long productoId, Usuario autor, String texto) {
        Producto p = obtener(productoId);
        if (p.getVendedor().getId().equals(autor.getId())) {
            throw new NegocioException("No puedes preguntar en tu propia publicación");
        }
        String limpio = texto == null ? "" : texto.trim();
        if (limpio.length() < 5 || limpio.length() > 500) {
            throw new NegocioException("La pregunta debe tener entre 5 y 500 caracteres");
        }
        preguntas.save(new Pregunta(p, autor, limpio));
    }
}
