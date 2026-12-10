package com.tiendavirtual.web;

import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Íconos de línea dibujados como SVG, para no depender de librerías externas.
 * Uso en las vistas: th:utext="${@iconos.svg('cart')}".
 */
@Component("iconos")
public class Iconos {

    private static final Map<String, String> TRAZOS = Map.ofEntries(
            Map.entry("search", "<circle cx='11' cy='11' r='7'/><path d='M20 20l-3.5-3.5'/>"),
            Map.entry("cart", "<path d='M3 4h2l2.4 11.2a2 2 0 0 0 2 1.6h7.7a2 2 0 0 0 2-1.5L21 8H6.2'/><circle cx='10' cy='20.5' r='1.3'/><circle cx='17' cy='20.5' r='1.3'/>"),
            Map.entry("user", "<circle cx='12' cy='8' r='4'/><path d='M4 21c0-4 3.6-7 8-7s8 3 8 7'/>"),
            Map.entry("truck", "<path d='M3 6h11v9H3z'/><path d='M14 9h4l3 3v3h-7'/><circle cx='7' cy='17.5' r='1.8'/><circle cx='17' cy='17.5' r='1.8'/>"),
            Map.entry("shield", "<path d='M12 3l8 3v6c0 4.5-3.4 8.3-8 9-4.6-.7-8-4.5-8-9V6z'/><path d='M9 12l2 2 4-4'/>"),
            Map.entry("card", "<rect x='3' y='5' width='18' height='14' rx='2'/><path d='M3 10h18M7 15h3'/>"),
            Map.entry("box", "<path d='M21 8l-9-5-9 5 9 5 9-5z'/><path d='M3 8v8l9 5 9-5V8M12 13v8'/>"),
            Map.entry("tag", "<path d='M3 12V4h8l10 10-8 8z'/><circle cx='7.5' cy='7.5' r='1.5'/>"),
            Map.entry("plus", "<path d='M12 5v14M5 12h14'/>"),
            Map.entry("trash", "<path d='M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13'/>"),
            Map.entry("edit", "<path d='M4 20h4L19 9l-4-4L4 16z'/><path d='M13 7l4 4'/>"),
            Map.entry("pause", "<rect x='6' y='5' width='4' height='14' rx='1'/><rect x='14' y='5' width='4' height='14' rx='1'/>"),
            Map.entry("play", "<path d='M7 5l12 7-12 7z'/>"),
            Map.entry("chat", "<path d='M4 5h16v11H9l-5 4z'/>"),
            Map.entry("chart", "<path d='M4 20V10M10 20V4M16 20v-7M22 20H2'/>"),
            Map.entry("users", "<circle cx='9' cy='8' r='3.5'/><path d='M2.5 20c0-3.6 2.9-6 6.5-6s6.5 2.4 6.5 6'/><path d='M16 4.5a3.5 3.5 0 0 1 0 7M18 14c2.2.6 3.5 2.8 3.5 6'/>"),
            Map.entry("key", "<circle cx='8' cy='14' r='4'/><path d='M11 11l9-9M16 6l3 3'/>"),
            Map.entry("grid", "<rect x='3' y='3' width='7' height='7' rx='1'/><rect x='14' y='3' width='7' height='7' rx='1'/><rect x='3' y='14' width='7' height='7' rx='1'/><rect x='14' y='14' width='7' height='7' rx='1'/>"),
            Map.entry("logout", "<path d='M15 4h4v16h-4M10 8l-4 4 4 4M6 12h11'/>"),
            Map.entry("check", "<path d='M5 12l5 5 9-10'/>"),
            Map.entry("star", "<path d='M12 3l2.7 5.6 6.1.9-4.4 4.3 1 6.1L12 17l-5.4 2.9 1-6.1L3.2 9.5l6.1-.9z'/>"),
            Map.entry("pin", "<path d='M12 21s7-6.1 7-11.5A7 7 0 0 0 5 9.5C5 14.9 12 21 12 21z'/><circle cx='12' cy='9.5' r='2.5'/>"),
            Map.entry("store", "<path d='M3 9l2-5h14l2 5M3 9h18v2a3 3 0 0 1-6 0 3 3 0 0 1-6 0 3 3 0 0 1-6 0zM5 13v7h14v-7'/>"),
            Map.entry("arrow-right", "<path d='M5 12h14M13 6l6 6-6 6'/>"),
            // Íconos de categorías
            Map.entry("laptop", "<rect x='4' y='5' width='16' height='11' rx='1.5'/><path d='M2 19h20'/>"),
            Map.entry("phone", "<rect x='7' y='2.5' width='10' height='19' rx='2'/><path d='M11 18.5h2'/>"),
            Map.entry("home", "<path d='M3 11l9-7 9 7'/><path d='M5 10v10h14V10M10 20v-6h4v6'/>"),
            Map.entry("dumbbell", "<path d='M6.5 6.5v11M17.5 6.5v11M3.5 9v6M20.5 9v6M6.5 12h11'/>"),
            Map.entry("shirt", "<path d='M8 3l4 2 4-2 5 4-3 3-2-1v12H8V9L6 10 3 7z'/>"),
            Map.entry("book", "<path d='M4 4.5A1.5 1.5 0 0 1 5.5 3H20v15H5.5A1.5 1.5 0 0 0 4 19.5zM4 19.5A1.5 1.5 0 0 0 5.5 21H20'/>"),
            Map.entry("gamepad", "<path d='M7 7h10a5 5 0 0 1 4.8 6.4l-1 3.3a2.3 2.3 0 0 1-3.9.9L15 15.5H9l-1.9 2.1a2.3 2.3 0 0 1-3.9-.9l-1-3.3A5 5 0 0 1 7 7z'/><path d='M8 10v3M6.5 11.5h3M15.5 11h.01M17.5 12.5h.01'/>"));

    public static final java.util.List<String> CATEGORIAS = java.util.List.of(
            "laptop", "phone", "home", "dumbbell", "shirt", "book", "gamepad", "tag", "box", "store");

    /** SVG completo listo para insertar en la página. */
    public String svg(String nombre) {
        return svg(nombre, 20);
    }

    public String svg(String nombre, int tamano) {
        return "<svg class='icon' width='" + tamano + "' height='" + tamano + "' viewBox='0 0 24 24' fill='none' "
                + "stroke='currentColor' stroke-width='1.8' stroke-linecap='round' stroke-linejoin='round' aria-hidden='true'>"
                + trazo(nombre) + "</svg>";
    }

    public String trazo(String nombre) {
        return TRAZOS.getOrDefault(nombre, TRAZOS.get("tag"));
    }

    public java.util.List<String> getCategorias() {
        return CATEGORIAS;
    }
}
