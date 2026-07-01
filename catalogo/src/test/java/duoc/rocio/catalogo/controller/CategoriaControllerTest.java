package duoc.rocio.catalogo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import duoc.rocio.catalogo.model.Categoria;
import duoc.rocio.catalogo.service.CategoriaService;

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

@WebMvcTest(CategoriaController.class)
@ActiveProfiles("test")
public class CategoriaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoriaService categoriaService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        objectMapper = new ObjectMapper();
    }

    // --- GET / ---

    @Test
    void obtenerCategorias_Exito() throws Exception {
        Categoria c1 = new Categoria(1L, "Electrónica", "Artículos electrónicos");
        Categoria c2 = new Categoria(2L, "Hogar", "Cosas de casa");

        Mockito.when(categoriaService.obtenerCategorias()).thenReturn(Arrays.asList(c1, c2));

        mockMvc.perform(get("/api/ecomarket/v1/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nombre", is("Electrónica")))
                .andExpect(jsonPath("$[1].descripcion", is("Cosas de casa")));
    }

    // --- GET /{idCategoria} ---

    @Test
    void obtenerCategoriaPorId_Existe() throws Exception {
        Categoria c1 = new Categoria(1L, "Electrónica", "Artículos electrónicos");

        Mockito.when(categoriaService.obtenerCategoriaPorId(1L)).thenReturn(Optional.of(c1));

        mockMvc.perform(get("/api/ecomarket/v1/categorias/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCategoria", is(1)))
                .andExpect(jsonPath("$.nombre", is("Electrónica")));
    }

    @Test
    void obtenerCategoriaPorId_NoExiste() throws Exception {
        Mockito.when(categoriaService.obtenerCategoriaPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/ecomarket/v1/categorias/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Categoría no encontrada"));
    }

    // --- GET /buscar ---

    @Test
    void buscarPorNombre_Exito() throws Exception {
        Categoria c1 = new Categoria(1L, "Mascotas", "Para animales");

        Mockito.when(categoriaService.buscarPorNombre("Mascotas")).thenReturn(List.of(c1));

        mockMvc.perform(get("/api/ecomarket/v1/categorias/buscar").param("nombre", "Mascotas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre", is("Mascotas")));
    }

    // --- POST / ---

    @Test
    void guardarCategoria_Exito() throws Exception {
        Categoria nueva = new Categoria(null, "Deportes", "Artículos deportivos");

        Mockito.when(categoriaService.guardarCategoria(any(Categoria.class))).thenReturn(0);

        mockMvc.perform(post("/api/ecomarket/v1/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nueva)))
                .andExpect(status().isCreated())
                .andExpect(content().string("Categoría registrada correctamente"));
    }

    @Test
    void guardarCategoria_Conflicto() throws Exception {
        Categoria nueva = new Categoria(null, "Deportes", "Artículos deportivos");

        Mockito.when(categoriaService.guardarCategoria(any(Categoria.class))).thenReturn(1);

        mockMvc.perform(post("/api/ecomarket/v1/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nueva)))
                .andExpect(status().isConflict())
                .andExpect(content().string("La categoría ya existe"));
    }

    @Test
    void guardarCategoria_Error500() throws Exception {
        Categoria nueva = new Categoria(null, "Deportes", "Artículos deportivos");

        // Retorna un número no contemplado en los IF para probar el internalServerError
        Mockito.when(categoriaService.guardarCategoria(any(Categoria.class))).thenReturn(99); 

        mockMvc.perform(post("/api/ecomarket/v1/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nueva)))
                .andExpect(status().isInternalServerError());
    }

    // --- PUT /{idCategoria} ---

    @Test
    void actualizarCategoria_Exito() throws Exception {
        Categoria actualizada = new Categoria(null, "Deportes Extremos", "Todo para el deporte");

        Mockito.when(categoriaService.actualizarCategoria(eq(1L), any(Categoria.class))).thenReturn(0);

        mockMvc.perform(put("/api/ecomarket/v1/categorias/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizada)))
                .andExpect(status().isOk())
                .andExpect(content().string("Categoría actualizada correctamente"));
    }

    @Test
    void actualizarCategoria_NoEncontrada() throws Exception {
        Categoria actualizada = new Categoria(null, "Deportes Extremos", "Todo para el deporte");

        Mockito.when(categoriaService.actualizarCategoria(eq(99L), any(Categoria.class))).thenReturn(1);

        mockMvc.perform(put("/api/ecomarket/v1/categorias/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizada)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Categoría no encontrada"));
    }

    @Test
    void actualizarCategoria_ConflictoNombre() throws Exception {
        Categoria actualizada = new Categoria(null, "Deportes Extremos", "Todo para el deporte");

        Mockito.when(categoriaService.actualizarCategoria(eq(1L), any(Categoria.class))).thenReturn(2);

        mockMvc.perform(put("/api/ecomarket/v1/categorias/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizada)))
                .andExpect(status().isConflict())
                .andExpect(content().string("Ya existe otra categoría con ese nombre"));
    }

    @Test
    void actualizarCategoria_Error500() throws Exception {
        Categoria actualizada = new Categoria(null, "Deportes Extremos", "Todo para el deporte");

        Mockito.when(categoriaService.actualizarCategoria(eq(1L), any(Categoria.class))).thenReturn(99);

        mockMvc.perform(put("/api/ecomarket/v1/categorias/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizada)))
                .andExpect(status().isInternalServerError());
    }

    // --- DELETE /{idCategoria} ---

    @Test
    void eliminarCategoria_Exito() throws Exception {
        Mockito.when(categoriaService.eliminarCategoria(1L)).thenReturn(0);

        mockMvc.perform(delete("/api/ecomarket/v1/categorias/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Categoría eliminada correctamente"));
    }

    @Test
    void eliminarCategoria_NoEncontrada() throws Exception {
        Mockito.when(categoriaService.eliminarCategoria(99L)).thenReturn(1);

        mockMvc.perform(delete("/api/ecomarket/v1/categorias/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Categoría no encontrada"));
    }

    @Test
    void eliminarCategoria_Error500() throws Exception {
        Mockito.when(categoriaService.eliminarCategoria(1L)).thenReturn(99);

        mockMvc.perform(delete("/api/ecomarket/v1/categorias/1"))
                .andExpect(status().isInternalServerError());
    }
}