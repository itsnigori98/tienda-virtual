package com.tiendavirtual.repository;

import com.tiendavirtual.model.Pregunta;
import com.tiendavirtual.model.Usuario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {

    List<Pregunta> findByProductoVendedorAndRespuestaIsNullOrderByFechaDesc(Usuario vendedor);
}
