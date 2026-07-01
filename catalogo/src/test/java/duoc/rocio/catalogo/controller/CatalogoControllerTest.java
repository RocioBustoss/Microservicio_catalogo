package duoc.rocio.catalogo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import duoc.rocio.catalogo.model.Catalogo;
import duoc.rocio.catalogo.service.CatalogoService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CatalogoController.class)
@ActiveProfiles("test")
public class CatalogoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CatalogoService catalogoService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        objectMapper = new ObjectMapper();
    }


    @Test
    void obtenerCatalogos_Exito() throws Exception {
        Catalogo c1 = new Catalogo(1L, 10L, 100L, "Catálogo Verano", "Ropa de verano", true);
        Catalogo c2 = new Catalogo(2L, 11L, 101L, "Catálogo Invierno", "Ropa de invierno", true);

        Mockito.when(catalogoService.obtenerCatalogos()).thenReturn(Arrays.asList(c1, c2));

        mockMvc.perform(get("/api/ecomarket/v1/catalogos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nombre", is("Catálogo Verano")))
                .andExpect(jsonPath("$[1].idTienda", is(11)));
    }


    @Test
    void obtenerCatalogoPorId_Existe() throws Exception {
        Catalogo c1 = new Catalogo(1L, 10L, 100L, "Catálogo Verano", "Ropa de verano", true);
        Mockito.when(catalogoService.obtenerCatalogoPorId(1L)).thenReturn(Optional.of(c1));

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCatalogo", is(1)))
                .andExpect(jsonPath("$.nombre", is("Catálogo Verano")));
    }

    @Test
    void obtenerCatalogoPorId_NoExiste() throws Exception {
        Mockito.when(catalogoService.obtenerCatalogoPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Catálogo no encontrado"));
    }


    @Test
    void obtenerCatalogoPorTienda_Existe() throws Exception {
        Catalogo c1 = new Catalogo(1L, 10L, 100L, "Catálogo Tienda", "Descripción", true);
        Mockito.when(catalogoService.obtenerCatalogoPorTienda(10L)).thenReturn(Optional.of(c1));

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/tienda/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idTienda", is(10)));
    }

    @Test
    void obtenerCatalogoPorTienda_NoExiste() throws Exception {
        Mockito.when(catalogoService.obtenerCatalogoPorTienda(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/tienda/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("No se encontró catálogo para la tienda indicada"));
    }


    @Test
    void obtenerCatalogoPorInventario_Existe() throws Exception {
        Catalogo c1 = new Catalogo(1L, 10L, 100L, "Catálogo Inv", "Descripción", true);
        Mockito.when(catalogoService.obtenerCatalogoPorInventario(100L)).thenReturn(Optional.of(c1));

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/inventario/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idInventario", is(100)));
    }

    @Test
    void obtenerCatalogoPorInventario_NoExiste() throws Exception {
        Mockito.when(catalogoService.obtenerCatalogoPorInventario(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/inventario/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("No se encontró catálogo para el inventario indicado"));
    }


    @Test
    void buscarPorNombre_Exito() throws Exception {
        Catalogo c1 = new Catalogo(1L, 10L, 100L, "Ofertas", "Promociones", true);
        Mockito.when(catalogoService.buscarPorNombre("Ofertas")).thenReturn(List.of(c1));

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/buscar").param("nombre", "Ofertas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre", is("Ofertas")));
    }


    @Test
    void buscarPorEstado_Exito() throws Exception {
        Catalogo c1 = new Catalogo(1L, 10L, 100L, "Activo", "Descripción", true);
        Mockito.when(catalogoService.buscarPorEstado(true)).thenReturn(List.of(c1));

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/estado").param("activo", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].activo", is(true)));
    }


    @Test
    void guardarCatalogo_Exito() throws Exception {
        Catalogo nuevo = new Catalogo(null, 10L, 100L, "Nuevo", "Desc", true);
        Mockito.when(catalogoService.guardarCatalogo(any(Catalogo.class))).thenReturn(0);

        mockMvc.perform(post("/api/ecomarket/v1/catalogos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isCreated())
                .andExpect(content().string("Catálogo registrado correctamente"));
    }

    @Test
    void guardarCatalogo_TiendaOcupada() throws Exception {
        Catalogo nuevo = new Catalogo(null, 10L, 100L, "Nuevo", "Desc", true);
        Mockito.when(catalogoService.guardarCatalogo(any(Catalogo.class))).thenReturn(1);

        mockMvc.perform(post("/api/ecomarket/v1/catalogos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isConflict())
                .andExpect(content().string("La tienda ya tiene un catálogo registrado"));
    }

    @Test
    void guardarCatalogo_InventarioOcupado() throws Exception {
        Catalogo nuevo = new Catalogo(null, 10L, 100L, "Nuevo", "Desc", true);
        Mockito.when(catalogoService.guardarCatalogo(any(Catalogo.class))).thenReturn(2);

        mockMvc.perform(post("/api/ecomarket/v1/catalogos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isConflict())
                .andExpect(content().string("El inventario ya se encuentra asociado a otro catálogo"));
    }

    @Test
    void guardarCatalogo_Error500() throws Exception {
        Catalogo nuevo = new Catalogo(null, 10L, 100L, "Nuevo", "Desc", true);
        Mockito.when(catalogoService.guardarCatalogo(any(Catalogo.class))).thenReturn(99); 

        mockMvc.perform(post("/api/ecomarket/v1/catalogos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isInternalServerError());
    }


    @Test
    void actualizarCatalogo_Exito() throws Exception {
        Catalogo actualizado = new Catalogo(null, 10L, 100L, "Editado", "Desc", true);
        Mockito.when(catalogoService.actualizarCatalogo(eq(1L), any(Catalogo.class))).thenReturn(0);

        mockMvc.perform(put("/api/ecomarket/v1/catalogos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizado)))
                .andExpect(status().isOk())
                .andExpect(content().string("Catálogo actualizado correctamente"));
    }

    @Test
    void actualizarCatalogo_NoEncontrado() throws Exception {
        Catalogo actualizado = new Catalogo(null, 10L, 100L, "Editado", "Desc", true);
        Mockito.when(catalogoService.actualizarCatalogo(eq(99L), any(Catalogo.class))).thenReturn(1);

        mockMvc.perform(put("/api/ecomarket/v1/catalogos/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizado)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Catálogo no encontrado"));
    }

    @Test
    void actualizarCatalogo_Error500() throws Exception {
        Catalogo actualizado = new Catalogo(null, 10L, 100L, "Editado", "Desc", true);
        Mockito.when(catalogoService.actualizarCatalogo(eq(1L), any(Catalogo.class))).thenReturn(99); // Valor inesperado

        mockMvc.perform(put("/api/ecomarket/v1/catalogos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizado)))
                .andExpect(status().isInternalServerError());
    }


    @Test
    void cambiarEstadoCatalogo_ActivarExito() throws Exception {
        Mockito.when(catalogoService.cambiarEstadoCatalogo(1L, true)).thenReturn(0);

        mockMvc.perform(put("/api/ecomarket/v1/catalogos/1/estado").param("activo", "true"))
                .andExpect(status().isOk())
                .andExpect(content().string("Catálogo activado correctamente"));
    }

    @Test
    void cambiarEstadoCatalogo_DesactivarExito() throws Exception {
        Mockito.when(catalogoService.cambiarEstadoCatalogo(1L, false)).thenReturn(0);

        mockMvc.perform(put("/api/ecomarket/v1/catalogos/1/estado").param("activo", "false"))
                .andExpect(status().isOk())
                .andExpect(content().string("Catálogo desactivado correctamente"));
    }

    @Test
    void cambiarEstadoCatalogo_NoEncontrado() throws Exception {
        Mockito.when(catalogoService.cambiarEstadoCatalogo(99L, true)).thenReturn(1);

        mockMvc.perform(put("/api/ecomarket/v1/catalogos/99/estado").param("activo", "true"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Catálogo no encontrado"));
    }

    @Test
    void cambiarEstadoCatalogo_Error500() throws Exception {
        Mockito.when(catalogoService.cambiarEstadoCatalogo(1L, true)).thenReturn(99);

        mockMvc.perform(put("/api/ecomarket/v1/catalogos/1/estado").param("activo", "true"))
                .andExpect(status().isInternalServerError());
    }


    @Test
    void eliminarCatalogo_Exito() throws Exception {
        Mockito.when(catalogoService.eliminarCatalogo(1L)).thenReturn(0);

        mockMvc.perform(delete("/api/ecomarket/v1/catalogos/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Catálogo eliminado correctamente"));
    }

    @Test
    void eliminarCatalogo_NoEncontrado() throws Exception {
        Mockito.when(catalogoService.eliminarCatalogo(99L)).thenReturn(1);

        mockMvc.perform(delete("/api/ecomarket/v1/catalogos/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Catálogo no encontrado"));
    }

    @Test
    void eliminarCatalogo_Error500() throws Exception {
        Mockito.when(catalogoService.eliminarCatalogo(1L)).thenReturn(99);

        mockMvc.perform(delete("/api/ecomarket/v1/catalogos/1"))
                .andExpect(status().isInternalServerError());
    }
}