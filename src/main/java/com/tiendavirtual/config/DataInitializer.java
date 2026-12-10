package com.tiendavirtual.config;

import com.tiendavirtual.model.*;
import com.tiendavirtual.repository.*;
import com.tiendavirtual.service.UsuarioService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Carga los datos de demostración la primera vez que arranca la aplicación. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final PermisoRepository permisos;
    private final RolRepository roles;
    private final UsuarioRepository usuarios;
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    private final PreguntaRepository preguntas;
    private final PasswordEncoder encoder;

    public DataInitializer(PermisoRepository permisos, RolRepository roles, UsuarioRepository usuarios,
                           CategoriaRepository categorias, ProductoRepository productos,
                           PreguntaRepository preguntas, PasswordEncoder encoder) {
        this.permisos = permisos;
        this.roles = roles;
        this.usuarios = usuarios;
        this.categorias = categorias;
        this.productos = productos;
        this.preguntas = preguntas;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (roles.count() > 0) {
            return;
        }

        Permiso comprar = permisos.save(new Permiso("COMPRAR_PRODUCTOS", "Agregar productos al carrito y hacer pedidos"));
        Permiso publicar = permisos.save(new Permiso(SecurityConfig.PERMISO_PUBLICAR, "Publicar y gestionar productos propios"));
        Permiso preguntar = permisos.save(new Permiso("HACER_PREGUNTAS", "Preguntar en las publicaciones"));
        Permiso gestionarUsuarios = permisos.save(new Permiso("GESTIONAR_USUARIOS", "Activar, desactivar y asignar roles"));
        Permiso gestionarCategorias = permisos.save(new Permiso("GESTIONAR_CATEGORIAS", "Crear categorías del catálogo"));

        Rol usuario = new Rol(UsuarioService.ROL_USUARIO, "Cliente que compra y vende en la tienda");
        usuario.getPermisos().add(comprar);
        usuario.getPermisos().add(publicar);
        usuario.getPermisos().add(preguntar);
        roles.save(usuario);

        Rol admin = new Rol(UsuarioService.ROL_ADMIN, "Administra usuarios, roles y catálogo");
        admin.getPermisos().add(gestionarUsuarios);
        admin.getPermisos().add(gestionarCategorias);
        roles.save(admin);

        Usuario administrador = usuario("Administrador", "admin@tiendavirtual.co", "Admin123*", "Cali", usuario, admin);
        Usuario laura = usuario("Laura Méndez", "laura@correo.com", "Laura123*", "Cali", usuario);
        Usuario andres = usuario("Andrés Rojas", "andres@correo.com", "Andres123*", "Bogotá", usuario);
        Usuario carlos = usuario("Carlos Ramírez", "carlos@correo.com", "Carlos123*", "Medellín", usuario);

        Map<String, Categoria> cat = new HashMap<>();
        cat.put("tec", categorias.save(new Categoria("Tecnología", "tecnologia", "laptop", "#4F46E5")));
        cat.put("cel", categorias.save(new Categoria("Celulares", "celulares", "phone", "#0EA5E9")));
        cat.put("hog", categorias.save(new Categoria("Hogar", "hogar", "home", "#F59E0B")));
        cat.put("dep", categorias.save(new Categoria("Deportes", "deportes", "dumbbell", "#10B981")));
        cat.put("mod", categorias.save(new Categoria("Moda", "moda", "shirt", "#EC4899")));
        cat.put("lib", categorias.save(new Categoria("Libros", "libros", "book", "#8B5CF6")));
        cat.put("vid", categorias.save(new Categoria("Videojuegos", "videojuegos", "gamepad", "#EF4444")));

        Producto portatil = producto(laura, cat.get("tec"), "Portátil Lenovo IdeaPad Slim 5 Ryzen 7 16 GB 512 GB SSD",
                "Portátil de 14 pulgadas con procesador AMD Ryzen 7, 16 GB de RAM y SSD de 512 GB. Pantalla Full HD IPS, "
                + "teclado retroiluminado y batería para toda la jornada. Ideal para programar, estudiar y trabajar.",
                "2899000", "3399000", 8, Condicion.NUEVO, true, 34, 2);
        producto(laura, cat.get("tec"), "Monitor LG UltraGear 27\" QHD 165 Hz",
                "Monitor IPS de 27 pulgadas con resolución QHD, 165 Hz y 1 ms de respuesta. Compatible con FreeSync y G-Sync. "
                + "Incluye base ajustable en altura y cable DisplayPort.",
                "1249000", "1499000", 12, Condicion.NUEVO, true, 21, 5);
        producto(laura, cat.get("tec"), "Teclado mecánico inalámbrico Keychron K2 switches marrones",
                "Teclado mecánico 75 % con conexión Bluetooth y USB-C, switches marrones táctiles y retroiluminación blanca. "
                + "Compatible con Windows y macOS.",
                "429000", null, 15, Condicion.NUEVO, false, 47, 9);
        producto(laura, cat.get("tec"), "Audífonos Sony WH-1000XM4 con cancelación de ruido",
                "Audífonos inalámbricos con cancelación de ruido líder, 30 horas de batería y carga rápida. "
                + "Usados en excelente estado, con estuche original y cable.",
                "689000", "899000", 3, Condicion.COMO_NUEVO, true, 18, 12);
        producto(andres, cat.get("cel"), "Samsung Galaxy A55 5G 256 GB",
                "Pantalla Super AMOLED de 6,6 pulgadas a 120 Hz, cámara principal de 50 MP con estabilización óptica, "
                + "256 GB de almacenamiento y batería de 5.000 mAh.",
                "1599000", "1899000", 10, Condicion.NUEVO, true, 56, 1);
        producto(andres, cat.get("cel"), "iPhone 13 128 GB azul medianoche",
                "iPhone 13 usado en muy buen estado, batería al 88 %. Se entrega con cable y caja original. "
                + "Liberado para cualquier operador.",
                "1950000", null, 2, Condicion.BUENO, false, 9, 3);
        producto(andres, cat.get("hog"), "Cafetera de espresso Oster con espumador de leche",
                "Cafetera de 15 bares para espresso, capuchino y latte. Tanque de agua removible de 1,5 litros "
                + "y vaporizador para espumar leche.",
                "529000", "649000", 6, Condicion.NUEVO, true, 27, 4);
        producto(andres, cat.get("hog"), "Silla ergonómica de oficina con soporte lumbar",
                "Silla con espaldar en malla transpirable, soporte lumbar ajustable, apoyabrazos 3D y reclinación "
                + "de hasta 135 grados. Soporta hasta 120 kg.",
                "749000", null, 9, Condicion.NUEVO, false, 15, 7);
        producto(andres, cat.get("hog"), "Lámpara de escritorio LED con carga inalámbrica",
                "Lámpara LED con tres tonos de luz, cinco niveles de brillo y base de carga inalámbrica para el celular.",
                "139000", null, 20, Condicion.NUEVO, false, 38, 10);
        producto(andres, cat.get("dep"), "Bicicleta de ruta Specialized Allez talla 54",
                "Bicicleta de ruta en aluminio, grupo Shimano Claris de 16 velocidades. Usada, con mantenimiento reciente "
                + "y llantas nuevas.",
                "2350000", null, 1, Condicion.BUENO, false, 2, 6);
        producto(andres, cat.get("dep"), "Mancuernas ajustables de 2 a 24 kg (par)",
                "Par de mancuernas ajustables con selector rápido: reemplazan 15 pares de pesas. Incluye base de soporte.",
                "899000", "1090000", 5, Condicion.NUEVO, true, 22, 8);
        producto(laura, cat.get("mod"), "Tenis Nike Air Max SC hombre",
                "Tenis con cámara de aire visible en el talón, parte superior en cuero sintético y suela de caucho. "
                + "Disponibles en talla 41.",
                "389000", "459000", 7, Condicion.NUEVO, false, 41, 11);
        producto(laura, cat.get("mod"), "Morral Samsonite para portátil de 15,6\"",
                "Morral con compartimento acolchado para portátil, bolsillo antirrobo trasero y puerto USB externo.",
                "319000", null, 11, Condicion.NUEVO, true, 19, 13);
        producto(carlos, cat.get("lib"), "Clean Code - Robert C. Martin (edición en español)",
                "Libro en excelente estado, sin subrayados. Un clásico sobre cómo escribir código legible y mantenible.",
                "98000", null, 2, Condicion.COMO_NUEVO, false, 6, 14);
        producto(carlos, cat.get("lib"), "Cien años de soledad - Gabriel García Márquez",
                "Edición conmemorativa de tapa dura. Usado, en buen estado.",
                "65000", null, 3, Condicion.BUENO, false, 12, 15);
        producto(laura, cat.get("vid"), "Consola PlayStation 5 Slim con dos controles",
                "PS5 Slim edición digital con 1 TB, dos controles DualSense y garantía de 6 meses.",
                "2499000", "2799000", 4, Condicion.NUEVO, true, 28, 2);
        producto(carlos, cat.get("vid"), "Nintendo Switch OLED + Mario Kart 8 Deluxe",
                "Consola Nintendo Switch modelo OLED usada con cuidado, incluye el juego Mario Kart 8 Deluxe y dock original.",
                "1290000", null, 1, Condicion.COMO_NUEVO, false, 4, 16);

        Pregunta q1 = preguntas.save(new Pregunta(portatil, carlos, "¿Trae Windows instalado y licenciado?"));
        q1.setRespuesta("Sí, viene con Windows 11 Home original y activado.");
        preguntas.save(new Pregunta(portatil, andres, "¿Se le puede ampliar la memoria RAM?"));
    }

    private Usuario usuario(String nombre, String email, String clave, String ciudad, Rol... asignados) {
        Usuario u = new Usuario(nombre, email, encoder.encode(clave), ciudad);
        for (Rol r : asignados) {
            u.getRoles().add(r);
        }
        return usuarios.save(u);
    }

    private Producto producto(Usuario vendedor, Categoria categoria, String titulo, String descripcion,
                              String precio, String anterior, int stock, Condicion condicion,
                              boolean envioGratis, int vendidos, int diasAtras) {
        Producto p = new Producto();
        p.setVendedor(vendedor);
        p.setCategoria(categoria);
        p.setTitulo(titulo);
        p.setDescripcion(descripcion);
        p.setPrecio(new BigDecimal(precio));
        p.setPrecioAnterior(anterior == null ? null : new BigDecimal(anterior));
        p.setStock(stock);
        p.setCondicion(condicion);
        p.setEnvioGratis(envioGratis);
        p.setVendidos(vendidos);
        p.setFechaPublicacion(LocalDateTime.now().minusDays(diasAtras));
        return productos.save(p);
    }
}
