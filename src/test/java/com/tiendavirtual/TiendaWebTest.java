package com.tiendavirtual;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class TiendaWebTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void laPortadaMuestraCategoriasYProductos() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tienda Virtual")))
                .andExpect(content().string(containsString("Tecnología")))
                .andExpect(content().string(containsString("Recién publicados")));
    }

    @Test
    void laBusquedaFiltraPorTexto() throws Exception {
        mvc.perform(get("/productos").param("q", "nintendo"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nintendo Switch OLED")))
                .andExpect(content().string(containsString("1 resultado")));
    }

    @Test
    void laBusquedaSinResultadosMuestraEstadoVacio() throws Exception {
        mvc.perform(get("/productos").param("q", "producto-que-no-existe"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No encontramos productos")));
    }

    @Test
    void elDetalleDeUnProductoSeMuestra() throws Exception {
        mvc.perform(get("/productos/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Preguntas y respuestas")));
    }

    @Test
    void unProductoInexistenteDevuelve404() throws Exception {
        mvc.perform(get("/productos/99999")).andExpect(status().isNotFound());
    }

    @Test
    void laImagenDelProductoEsSvg() throws Exception {
        mvc.perform(get("/productos/1/imagen.svg"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<svg")));
    }

    @Test
    void venderExigeIniciarSesion() throws Exception {
        mvc.perform(get("/vender")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void cualquieraPuedeAgregarAlCarritoPeroElCheckoutPideSesion() throws Exception {
        mvc.perform(post("/carrito/agregar").param("productoId", "2").param("cantidad", "1").with(csrf()))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/carrito/checkout")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithUserDetails("laura@correo.com")
    void unUsuarioSinRolAdminNoEntraALaAdministracion() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("laura@correo.com")
    void elVendedorVeSuPanel() throws Exception {
        mvc.perform(get("/vender"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Mis publicaciones")));
    }

    @Test
    @WithUserDetails("admin@tiendavirtual.co")
    void elAdministradorVeElResumenYLosUsuarios() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Últimos pedidos")));
        mvc.perform(get("/admin/usuarios")).andExpect(status().isOk())
                .andExpect(content().string(containsString("laura@correo.com")));
        mvc.perform(get("/admin/roles")).andExpect(status().isOk());
        mvc.perform(get("/admin/categorias")).andExpect(status().isOk());
    }

    @Test
    void elRegistroValidaQueLasContrasenasCoincidan() throws Exception {
        mvc.perform(post("/registro").with(csrf())
                        .param("nombre", "Prueba").param("email", "prueba@correo.com")
                        .param("password", "Clave1234").param("confirmacion", "Otra1234"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Crea tu cuenta")));
    }

    @Test
    void elRegistroCreaLaCuenta() throws Exception {
        mvc.perform(post("/registro").with(csrf())
                        .param("nombre", "Nueva Persona").param("email", "nueva@correo.com")
                        .param("password", "Clave1234").param("confirmacion", "Clave1234"))
                .andExpect(redirectedUrl("/login"));
    }
}
