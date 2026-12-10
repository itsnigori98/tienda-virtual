# Tienda Virtual

[![CI](https://github.com/itsnigori98/tienda-virtual/actions/workflows/ci.yml/badge.svg)](https://github.com/itsnigori98/tienda-virtual/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F)

Marketplace web para comprar y vender productos nuevos y usados, al estilo de Mercado Libre. Tiene catálogo con búsqueda y filtros, carrito, checkout, panel de vendedor, preguntas al vendedor y un módulo de administración con **usuarios, roles y permisos**. Los precios están en pesos colombianos (COP).

![Página de inicio](docs/capturas/01-inicio.png)

## Funcionalidades

**Compradores**
- Catálogo con búsqueda por texto y filtros por categoría, condición y rango de precio, con orden por relevancia, precio o fecha y paginación.
- Ficha de producto con precio, descuento, cuotas, stock, vendedor, productos relacionados y preguntas y respuestas.
- Carrito en sesión, con cálculo de envío (gratis desde $ 150.000) y checkout con dirección de envío.
- Historial de compras con el detalle de cada pedido.

**Vendedores**
- Publicar, editar, pausar y reactivar productos, con validación de formularios.
- Responder preguntas de los compradores.
- Panel con publicaciones activas, ventas, ingresos y preguntas pendientes.

**Administración**
- Resumen general: usuarios, productos activos, pedidos y ventas.
- Activar o desactivar usuarios y asignarles roles.
- Crear roles y asignarles permisos (`COMPRAR_PRODUCTOS`, `PUBLICAR_PRODUCTOS`, `HACER_PREGUNTAS`, `GESTIONAR_USUARIOS`, `GESTIONAR_CATEGORIAS`).
- Crear categorías con ícono y color.

## Tecnologías

| Capa | Herramientas |
|---|---|
| Backend | Java 17, Spring Boot 3.5, Spring MVC, Spring Data JPA, Bean Validation |
| Seguridad | Spring Security: inicio de sesión con formulario, BCrypt, autorización por rol y por permiso, CSRF |
| Vistas | Thymeleaf + CSS propio, adaptable a móvil, sin frameworks de terceros |
| Datos | H2 en memoria con datos de demostración |
| Calidad | JUnit 5, MockMvc, Spring Security Test, GitHub Actions |

## Arquitectura

```
src/main/java/com/tiendavirtual
├── config       → seguridad, carga de datos de demostración y UserDetailsService
├── model        → entidades JPA (Usuario, Rol, Permiso, Producto, Categoria, Pedido, Pregunta…)
├── repository   → repositorios Spring Data con consultas JPQL para la búsqueda
├── service      → reglas de negocio (catálogo, carrito, pedidos, publicaciones, administración)
└── web          → controladores MVC, formularios (DTO) y ayudas para las vistas
```

- Los permisos de cada rol se cargan como *authorities*, así que las rutas se protegen por rol (`/admin/**`) o por permiso (`/vender/** → PUBLICAR_PRODUCTOS`).
- La confirmación de un pedido es transaccional: valida y descuenta el stock de cada producto, o no guarda nada.
- Las imágenes de los productos se generan como SVG, así que el proyecto no depende de archivos ni de servicios externos.

## Ejecutar en local

Solo necesitas Java 17 o superior:

```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

Abre http://localhost:8080. Para ejecutar las pruebas: `./mvnw verify`.

### Cuentas de demostración

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@tiendavirtual.co | Admin123* |
| Vendedora | laura@correo.com | Laura123* |
| Vendedor | andres@correo.com | Andres123* |
| Comprador | carlos@correo.com | Carlos123* |

La consola de H2 está en `/h2-console` (JDBC URL `jdbc:h2:mem:tienda`, usuario `sa`, sin contraseña).

## Capturas

| Catálogo | Ficha de producto |
|---|---|
| ![Catálogo](docs/capturas/02-catalogo.png) | ![Ficha de producto](docs/capturas/03-detalle.png) |

| Carrito | Pedido confirmado |
|---|---|
| ![Carrito](docs/capturas/04-carrito.png) | ![Pedido confirmado](docs/capturas/05-pedido.png) |

| Panel de vendedor | Administración |
|---|---|
| ![Panel de vendedor](docs/capturas/06-panel-vendedor.png) | ![Administración](docs/capturas/07-administracion.png) |

## Origen del proyecto

Este proyecto es un **rediseño hecho desde cero** a partir de la idea del proyecto de equipo *Berxilegon*, desarrollado en el curso Computación en Internet II de la Universidad Icesi con Mateo Berrio y Xilena Vidal. Esta versión reescribe por completo el código y la interfaz, con un diseño más profesional, carrito y pedidos, panel de vendedor, pruebas automatizadas e integración continua.

## Autor

**Nicolás Góngora Rincón**, estudiante de Ingeniería de Sistemas en la Universidad Icesi.
[LinkedIn](https://www.linkedin.com/in/nicolas-gongora-rincon) · [GitHub](https://github.com/itsnigori98)
