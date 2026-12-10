package com.tiendavirtual.web;

import com.tiendavirtual.model.Producto;
import com.tiendavirtual.service.CatalogoService;
import java.time.Duration;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Genera la imagen de cada producto como SVG a partir de su categoría: un degradado con el
 * color de la categoría y su ícono. Así el catálogo se ve uniforme sin guardar archivos.
 */
@RestController
public class ImagenController {

    private final CatalogoService catalogo;
    private final Iconos iconos;

    public ImagenController(CatalogoService catalogo, Iconos iconos) {
        this.catalogo = catalogo;
        this.iconos = iconos;
    }

    @GetMapping(value = "/productos/{id}/imagen.svg", produces = "image/svg+xml")
    public ResponseEntity<String> imagen(@PathVariable Long id) {
        Producto p = catalogo.obtener(id);
        String color = p.getCategoria().getColor();
        int variante = (int) (p.getId() % 4);
        String[][] posiciones = {{"20%", "18%"}, {"78%", "22%"}, {"25%", "80%"}, {"80%", "78%"}};
        String cx = posiciones[variante][0];
        String cy = posiciones[variante][1];
        String svg = """
                <svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 400 400'>
                  <defs>
                    <radialGradient id='g' cx='%s' cy='%s' r='95%%'>
                      <stop offset='0' stop-color='%s' stop-opacity='0.30'/>
                      <stop offset='1' stop-color='%s' stop-opacity='0.06'/>
                    </radialGradient>
                  </defs>
                  <rect width='400' height='400' fill='#F8FAFC'/>
                  <rect width='400' height='400' fill='url(#g)'/>
                  <circle cx='200' cy='200' r='118' fill='white' fill-opacity='0.75'/>
                  <g transform='translate(128 128) scale(6)' fill='none' stroke='%s' stroke-width='1.2'
                     stroke-linecap='round' stroke-linejoin='round'>%s</g>
                </svg>
                """.formatted(cx, cy, color, color, color, iconos.trazo(p.getCategoria().getIcono()));
        return ResponseEntity.ok()
                .contentType(MediaType.valueOf("image/svg+xml"))
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)))
                .body(svg);
    }
}
