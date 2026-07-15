package duoc.rocio.catalogo.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import com.fasterxml.jackson.databind.ObjectMapper;

import duoc.rocio.catalogo.dto.DetalleProductoDTO;
import duoc.rocio.catalogo.model.ProductoCatalogo;
import duoc.rocio.catalogo.service.ProductoCatalogoService;

@WebMvcTest(ProductoCatalogoController.class)
@ActiveProfiles("test")
public class ProductoCatalogoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductoCatalogoService productoCatalogoService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        objectMapper = new ObjectMapper();
    }


    @Test
    void obtenerProductosPorCatalogo_Exito() throws Exception {
        ProductoCatalogo p1 = new ProductoCatalogo(1L, 10L, "Prod 1", "Desc", BigDecimal.TEN, "url", true, null, null);
        Mockito.when(productoCatalogoService.obtenerProductosPorCatalogo(1L)).thenReturn(List.of(p1));

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/1/productos/admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre", is("Prod 1")));
    }

    @Test
    void obtenerProductosPorCatalogo_Vacio() throws Exception {
        Mockito.when(productoCatalogoService.obtenerProductosPorCatalogo(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/1/productos/admin"))
                .andExpect(status().isOk())
                .andExpect(content().string("El catálogo no contiene productos"));
    }


    @Test
    void obtenerProductosVisibles_Exito() throws Exception {
        ProductoCatalogo p1 = new ProductoCatalogo(1L, 10L, "Prod Visible", "Desc", BigDecimal.TEN, "url", true, null, null);
        Mockito.when(productoCatalogoService.obtenerProductosVisibles(1L)).thenReturn(List.of(p1));

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/1/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre", is("Prod Visible")));
    }

    @Test
    void obtenerProductosVisibles_Vacio() throws Exception {
        Mockito.when(productoCatalogoService.obtenerProductosVisibles(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/1/productos"))
                .andExpect(status().isOk())
                .andExpect(content().string("No existen productos visibles en el catálogo"));
    }


    @Test
    void obtenerProductoPorId_Existe() throws Exception {
        ProductoCatalogo p1 = new ProductoCatalogo(1L, 10L, "Prod", "Desc", BigDecimal.TEN, "url", true, null, null);
        Mockito.when(productoCatalogoService.obtenerProductoPorId(1L, 1L)).thenReturn(Optional.of(p1));

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/1/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idProductoCatalogo", is(1)));
    }

    @Test
    void obtenerProductoPorId_NoExiste() throws Exception {
        Mockito.when(productoCatalogoService.obtenerProductoPorId(1L, 99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/1/productos/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Producto no encontrado en el catálogo indicado"));
    }


    
    @Test
    void agregarProducto_Exito() throws Exception {
        ProductoCatalogo nuevo = new ProductoCatalogo(null, 10L, "Nuevo", "Desc", BigDecimal.TEN, "url", true, null, null);
        Mockito.when(productoCatalogoService.agregarProducto(eq(1L), eq(2L), any(ProductoCatalogo.class))).thenReturn(0);

        mockMvc.perform(post("/api/ecomarket/v1/catalogos/1/productos/categoria/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isCreated())
                .andExpect(content().string("Producto agregado al catálogo correctamente"));
    }

    @Test
    void agregarProducto_CatalogoNoEncontrado() throws Exception {
        ProductoCatalogo nuevo = new ProductoCatalogo(null, 10L, "Nuevo", "Desc", BigDecimal.TEN, "url", true, null, null);
        Mockito.when(productoCatalogoService.agregarProducto(eq(1L), eq(2L), any(ProductoCatalogo.class))).thenReturn(1);

        mockMvc.perform(post("/api/ecomarket/v1/catalogos/1/productos/categoria/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Catálogo no encontrado"));
    }

    @Test
    void agregarProducto_CategoriaNoEncontrada() throws Exception {
        ProductoCatalogo nuevo = new ProductoCatalogo(null, 10L, "Nuevo", "Desc", BigDecimal.TEN, "url", true, null, null);
        Mockito.when(productoCatalogoService.agregarProducto(eq(1L), eq(2L), any(ProductoCatalogo.class))).thenReturn(2);

        mockMvc.perform(post("/api/ecomarket/v1/catalogos/1/productos/categoria/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Categoría no encontrada"));
    }

    @Test
    void agregarProducto_Conflicto() throws Exception {
        ProductoCatalogo nuevo = new ProductoCatalogo(null, 10L, "Nuevo", "Desc", BigDecimal.TEN, "url", true, null, null);
        Mockito.when(productoCatalogoService.agregarProducto(eq(1L), eq(2L), any(ProductoCatalogo.class))).thenReturn(3);

        mockMvc.perform(post("/api/ecomarket/v1/catalogos/1/productos/categoria/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isConflict())
                .andExpect(content().string("El producto ya existe en este catálogo"));
    }

    @Test
    void agregarProducto_Error500() throws Exception {
        ProductoCatalogo nuevo = new ProductoCatalogo(null, 10L, "Nuevo", "Desc", BigDecimal.TEN, "url", true, null, null);
        Mockito.when(productoCatalogoService.agregarProducto(eq(1L), eq(2L), any(ProductoCatalogo.class))).thenReturn(99);

        mockMvc.perform(post("/api/ecomarket/v1/catalogos/1/productos/categoria/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void agregarProducto_ProductoNoExisteEnInventario() throws Exception {
        ProductoCatalogo nuevo = new ProductoCatalogo(null, 999L, "Producto Falso", "Desc", BigDecimal.TEN, "url", true, null, null);
        
        Mockito.when(productoCatalogoService.agregarProducto(eq(1L), eq(2L), any(ProductoCatalogo.class))).thenReturn(4);

        mockMvc.perform(post("/api/ecomarket/v1/catalogos/1/productos/categoria/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isBadRequest()) // HTTP 400
                .andExpect(content().string("Error: El ID de producto de inventario no existe en el inventario asignado a este catálogo"));
    }

    @Test
    void agregarProducto_ServicioInventarioCaido() throws Exception {
        ProductoCatalogo nuevo = new ProductoCatalogo(null, 10L, "Nuevo", "Desc", BigDecimal.TEN, "url", true, null, null);
        
        Mockito.when(productoCatalogoService.agregarProducto(eq(1L), eq(2L), any(ProductoCatalogo.class))).thenReturn(5);


        mockMvc.perform(post("/api/ecomarket/v1/catalogos/1/productos/categoria/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isServiceUnavailable()) // HTTP 503
                .andExpect(content().string("No se pudo verificar el producto porque el servicio de Inventario está fuera de línea"));
    }


    @Test
    void buscarPorNombre_Exito() throws Exception {
        ProductoCatalogo p1 = new ProductoCatalogo(1L, 10L, "Silla", "Desc", BigDecimal.TEN, "url", true, null, null);
        Mockito.when(productoCatalogoService.buscarPorNombre(1L, "Silla")).thenReturn(List.of(p1));

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/1/productos/buscar").param("nombre", "Silla"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void buscarPorNombre_Vacio() throws Exception {
        Mockito.when(productoCatalogoService.buscarPorNombre(1L, "Fantasma")).thenReturn(List.of());

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/1/productos/buscar").param("nombre", "Fantasma"))
                .andExpect(status().isOk())
                .andExpect(content().string("No se encontraron productos con ese nombre"));
    }


    @Test
    void filtrarPorCategoria_Exito() throws Exception {
        ProductoCatalogo p1 = new ProductoCatalogo(1L, 10L, "Prod", "Desc", BigDecimal.TEN, "url", true, null, null);
        Mockito.when(productoCatalogoService.filtrarPorCategoria(1L, 2L)).thenReturn(List.of(p1));

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/1/productos/categoria/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void filtrarPorCategoria_Vacio() throws Exception {
        Mockito.when(productoCatalogoService.filtrarPorCategoria(1L, 2L)).thenReturn(List.of());

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/1/productos/categoria/2"))
                .andExpect(status().isOk())
                .andExpect(content().string("No existen productos visibles en esa categoría"));
    }


    @Test
    void filtrarPorPrecio_Exito() throws Exception {
        ProductoCatalogo p1 = new ProductoCatalogo(1L, 10L, "Prod", "Desc", BigDecimal.TEN, "url", true, null, null);
        Mockito.when(productoCatalogoService.filtrarPorPrecio(eq(1L), any(BigDecimal.class), any(BigDecimal.class)))
               .thenReturn(List.of(p1));

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/1/productos/precio")
                        .param("min", "5.0")
                        .param("max", "15.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void filtrarPorPrecio_Vacio() throws Exception {
        Mockito.when(productoCatalogoService.filtrarPorPrecio(eq(1L), any(BigDecimal.class), any(BigDecimal.class)))
               .thenReturn(List.of());

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/1/productos/precio")
                        .param("min", "5.0")
                        .param("max", "15.0"))
                .andExpect(status().isOk())
                .andExpect(content().string("No existen productos dentro del rango de precio"));
    }


    @Test
    void actualizarProducto_Exito() throws Exception {
        ProductoCatalogo actualizado = new ProductoCatalogo(null, 10L, "Act", "Desc", BigDecimal.TEN, "url", true, null, null);
        Mockito.when(productoCatalogoService.actualizarProducto(eq(1L), eq(1L), any(ProductoCatalogo.class))).thenReturn(0);

        mockMvc.perform(put("/api/ecomarket/v1/catalogos/1/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizado)))
                .andExpect(status().isOk())
                .andExpect(content().string("Producto actualizado correctamente"));
    }

    @Test
    void actualizarProducto_NoEncontrado() throws Exception {
        ProductoCatalogo actualizado = new ProductoCatalogo(null, 10L, "Act", "Desc", BigDecimal.TEN, "url", true, null, null);
        Mockito.when(productoCatalogoService.actualizarProducto(eq(1L), eq(99L), any(ProductoCatalogo.class))).thenReturn(1);

        mockMvc.perform(put("/api/ecomarket/v1/catalogos/1/productos/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizado)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Producto no encontrado en el catálogo indicado"));
    }

    @Test
    void actualizarProducto_Error500() throws Exception {
        ProductoCatalogo actualizado = new ProductoCatalogo(null, 10L, "Act", "Desc", BigDecimal.TEN, "url", true, null, null);
        Mockito.when(productoCatalogoService.actualizarProducto(eq(1L), eq(1L), any(ProductoCatalogo.class))).thenReturn(99);

        mockMvc.perform(put("/api/ecomarket/v1/catalogos/1/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizado)))
                .andExpect(status().isInternalServerError());
    }


    @Test
    void cambiarVisibilidad_Publicado() throws Exception {
        Mockito.when(productoCatalogoService.cambiarVisibilidad(1L, 1L, true)).thenReturn(0);

        mockMvc.perform(put("/api/ecomarket/v1/catalogos/1/productos/1/visibilidad").param("visible", "true"))
                .andExpect(status().isOk())
                .andExpect(content().string("Producto publicado correctamente"));
    }

    @Test
    void cambiarVisibilidad_Ocultado() throws Exception {
        Mockito.when(productoCatalogoService.cambiarVisibilidad(1L, 1L, false)).thenReturn(1);

        mockMvc.perform(put("/api/ecomarket/v1/catalogos/1/productos/1/visibilidad").param("visible", "false"))
                .andExpect(status().isOk())
                .andExpect(content().string("Producto ocultado correctamente"));
    }

    @Test
    void cambiarVisibilidad_NoEncontrado() throws Exception {
        Mockito.when(productoCatalogoService.cambiarVisibilidad(1L, 99L, true)).thenReturn(2);

        mockMvc.perform(put("/api/ecomarket/v1/catalogos/1/productos/99/visibilidad").param("visible", "true"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Producto no encontrado en el catálogo indicado"));
    }

    @Test
    void cambiarVisibilidad_Error500() throws Exception {
        Mockito.when(productoCatalogoService.cambiarVisibilidad(1L, 1L, true)).thenReturn(99);

        mockMvc.perform(put("/api/ecomarket/v1/catalogos/1/productos/1/visibilidad").param("visible", "true"))
                .andExpect(status().isInternalServerError());
    }


    @Test
    void eliminarProducto_Exito() throws Exception {
        Mockito.when(productoCatalogoService.eliminarProducto(1L, 1L)).thenReturn(0);

        mockMvc.perform(delete("/api/ecomarket/v1/catalogos/1/productos/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Producto eliminado del catálogo correctamente"));
    }

    @Test
    void eliminarProducto_NoEncontrado() throws Exception {
        Mockito.when(productoCatalogoService.eliminarProducto(1L, 99L)).thenReturn(1);

        mockMvc.perform(delete("/api/ecomarket/v1/catalogos/1/productos/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Producto no encontrado en el catálogo indicado"));
    }

    @Test
    void eliminarProducto_Error500() throws Exception {
        Mockito.when(productoCatalogoService.eliminarProducto(1L, 1L)).thenReturn(99);

        mockMvc.perform(delete("/api/ecomarket/v1/catalogos/1/productos/1"))
                .andExpect(status().isInternalServerError());
    }


    @Test
    void obtenerDetalleProducto_Exito() throws Exception {
        DetalleProductoDTO detalle = new DetalleProductoDTO(1L, 10L, "Prod", "Desc", BigDecimal.TEN, "url", "Cat", true, 50, "DISPONIBLE", true);
        Mockito.when(productoCatalogoService.obtenerDetalleProducto(1L, 1L)).thenReturn(detalle);

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/1/productos/1/detalle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Prod")))
                .andExpect(jsonPath("$.stockDisponible", is(50)));
    }

    @Test
    void obtenerDetalleProducto_IllegalArgumentException() throws Exception {
        Mockito.when(productoCatalogoService.obtenerDetalleProducto(1L, 99L))
               .thenThrow(new IllegalArgumentException("Producto no encontrado en el catálogo indicado"));

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/1/productos/99/detalle"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Producto no encontrado en el catálogo indicado"));
    }

    @Test
    void obtenerDetalleProducto_IllegalStateException() throws Exception {
        Mockito.when(productoCatalogoService.obtenerDetalleProducto(1L, 1L))
               .thenThrow(new IllegalStateException("Inventario no entregó información del producto"));

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/1/productos/1/detalle"))
                .andExpect(status().isBadGateway())
                .andExpect(content().string("Inventario no entregó información del producto"));
    }

    @Test
    void obtenerDetalleProducto_HttpClientErrorExceptionNotFound() throws Exception {
        HttpClientErrorException.NotFound exceptionMock = Mockito.mock(HttpClientErrorException.NotFound.class);
        Mockito.when(productoCatalogoService.obtenerDetalleProducto(1L, 1L)).thenThrow(exceptionMock);

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/1/productos/1/detalle"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("El producto relacionado no existe en el inventario de la tienda"));
    }

    @Test
    void obtenerDetalleProducto_RestClientException() throws Exception {
        Mockito.when(productoCatalogoService.obtenerDetalleProducto(1L, 1L))
               .thenThrow(new RestClientException("Error de conexión"));

        mockMvc.perform(get("/api/ecomarket/v1/catalogos/1/productos/1/detalle"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().string("No fue posible comunicarse con el servicio de inventario"));
    }
}