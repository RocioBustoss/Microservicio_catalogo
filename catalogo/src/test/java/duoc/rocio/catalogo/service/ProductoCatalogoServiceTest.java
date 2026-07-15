package duoc.rocio.catalogo.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import duoc.rocio.catalogo.dto.DetalleProductoDTO;
import duoc.rocio.catalogo.dto.InventarioProductoDTO;
import duoc.rocio.catalogo.model.Catalogo;
import duoc.rocio.catalogo.model.Categoria;
import duoc.rocio.catalogo.model.ProductoCatalogo;
import duoc.rocio.catalogo.repository.CatalogoRepository;
import duoc.rocio.catalogo.repository.CategoriaRepository;
import duoc.rocio.catalogo.repository.ProductoCatalogoRepository;

public class ProductoCatalogoServiceTest {

    @Mock
    private ProductoCatalogoRepository productoCatalogoRepository;

    @Mock
    private CatalogoRepository catalogoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ProductoCatalogoService productoCatalogoService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void obtenerProductosPorCatalogo_Exito() {
        when(productoCatalogoRepository.findByCatalogo_IdCatalogo(1L)).thenReturn(List.of(new ProductoCatalogo()));
        
        List<ProductoCatalogo> res = productoCatalogoService.obtenerProductosPorCatalogo(1L);
        
        assertEquals(1, res.size());
    }

    @Test
    void obtenerProductosVisibles_Exito() {
        when(productoCatalogoRepository.findByCatalogo_IdCatalogoAndVisibleTrue(1L)).thenReturn(List.of(new ProductoCatalogo()));
            
        List<ProductoCatalogo> res = productoCatalogoService.obtenerProductosVisibles(1L);
        
        assertEquals(1, res.size());
    }

    @Test
    void obtenerProductoPorId_Existe() {
        ProductoCatalogo p = new ProductoCatalogo();
        
        when(productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(1L, 1L)).thenReturn(Optional.of(p));

        Optional<ProductoCatalogo> res = productoCatalogoService.obtenerProductoPorId(1L, 1L);
        
        assertTrue(res.isPresent());
        assertEquals(p, res.get());
    }

    @Test
    void obtenerProductoPorId_NoExiste() {
        when(productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(1L, 1L)).thenReturn(Optional.empty());

        Optional<ProductoCatalogo> res = productoCatalogoService.obtenerProductoPorId(1L, 1L);
        
        assertTrue(res.isEmpty());
    }

@Test
    void agregarProducto_CatalogoNoEncontrado_Retorna1() {
        when(catalogoRepository.findById(1L)).thenReturn(Optional.empty());

        int resultado = productoCatalogoService.agregarProducto(1L, 2L, new ProductoCatalogo());

        assertEquals(1, resultado);
        verify(productoCatalogoRepository, times(0)).save(any());
    }

    @Test
    void agregarProducto_CategoriaNoEncontrada_Retorna2() {
        when(catalogoRepository.findById(1L)).thenReturn(Optional.of(new Catalogo()));
        when(categoriaRepository.findById(2L)).thenReturn(Optional.empty());

        int resultado = productoCatalogoService.agregarProducto(1L, 2L, new ProductoCatalogo());

        assertEquals(2, resultado);
        verify(productoCatalogoRepository, times(0)).save(any());
    }

    @Test
    void agregarProducto_ProductoYaExisteEnCatalogo_Retorna3() {
        Catalogo catalogo = new Catalogo();
        Categoria categoria = new Categoria();
        ProductoCatalogo nuevoProd = new ProductoCatalogo();
        nuevoProd.setIdProductoInventario(100L);

        when(catalogoRepository.findById(1L)).thenReturn(Optional.of(catalogo));
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(categoria));
        // Simulamos que el producto ya fue agregado antes
        when(productoCatalogoRepository.existsByCatalogo_IdCatalogoAndIdProductoInventario(1L, 100L)).thenReturn(true);

        int resultado = productoCatalogoService.agregarProducto(1L, 2L, nuevoProd);

        assertEquals(3, resultado);
        verify(productoCatalogoRepository, times(0)).save(any());
    }

@Test
    void agregarProducto_NoExisteEnMicroservicioInventario_Retorna4() {
        Catalogo catalogo = new Catalogo();
        catalogo.setIdInventario(5L);
        
        Categoria categoria = new Categoria();
        
        ProductoCatalogo nuevoProd = new ProductoCatalogo();
        nuevoProd.setIdProductoInventario(999L);

        when(catalogoRepository.findById(1L)).thenReturn(Optional.of(catalogo));
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(categoria));
        when(productoCatalogoRepository.existsByCatalogo_IdCatalogoAndIdProductoInventario(1L, 999L)).thenReturn(false);
        
        when(restTemplate.getForEntity(anyString(), eq(Object.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        int resultado = productoCatalogoService.agregarProducto(1L, 2L, nuevoProd);

        assertEquals(4, resultado); 
        verify(productoCatalogoRepository, times(0)).save(any());
    }

    @Test
    void agregarProducto_ServicioInventarioCaido_Retorna5() {
        Catalogo catalogo = new Catalogo();
        catalogo.setIdInventario(5L);
        Categoria categoria = new Categoria();
        ProductoCatalogo nuevoProd = new ProductoCatalogo();
        nuevoProd.setIdProductoInventario(100L);

        when(catalogoRepository.findById(1L)).thenReturn(Optional.of(catalogo));
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(categoria));
        when(productoCatalogoRepository.existsByCatalogo_IdCatalogoAndIdProductoInventario(1L, 100L)).thenReturn(false);
        
        // ¡LA MAGIA AQUÍ! Simulamos que el microservicio está apagado o no responde
        when(restTemplate.getForEntity(anyString(), eq(Object.class)))
                .thenThrow(new RestClientException("Connection refused"));

        int resultado = productoCatalogoService.agregarProducto(1L, 2L, nuevoProd);

        assertEquals(5, resultado); // Manejo de resiliencia validado
        verify(productoCatalogoRepository, times(0)).save(any());
    }

    @Test
    void buscarPorNombre_Exito() {
        when(productoCatalogoRepository.findByCatalogo_IdCatalogoAndNombreContainingIgnoreCaseAndVisibleTrue(1L, "test")).thenReturn(List.of(new ProductoCatalogo()));
            
        List<ProductoCatalogo> res = productoCatalogoService.buscarPorNombre(1L, "test");
        
        assertEquals(1, res.size());
    }

    @Test
    void filtrarPorCategoria_Exito() {
        when(productoCatalogoRepository.findByCatalogo_IdCatalogoAndCategoria_IdCategoriaAndVisibleTrue(1L, 1L)).thenReturn(List.of(new ProductoCatalogo()));
            
        List<ProductoCatalogo> res = productoCatalogoService.filtrarPorCategoria(1L, 1L);
        
        assertEquals(1, res.size());
    }

    @Test
    void filtrarPorPrecio_Exito() {
        BigDecimal min = new BigDecimal("10.0");
        BigDecimal max = new BigDecimal("50.0");
        
        when(productoCatalogoRepository.findByCatalogo_IdCatalogoAndPrecioBetweenAndVisibleTrue(1L, min, max)).thenReturn(List.of(new ProductoCatalogo()));
            
        List<ProductoCatalogo> res = productoCatalogoService.filtrarPorPrecio(1L, min, max);
        
        assertEquals(1, res.size());
    }

    @Test
    void actualizarProducto_NoEncontrado() {
        when(productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(1L, 1L)).thenReturn(Optional.empty());

        int res = productoCatalogoService.actualizarProducto(1L, 1L, new ProductoCatalogo());
        
        assertEquals(1, res);
    }

    @Test
    void actualizarProducto_Exito() {
        ProductoCatalogo pActual = new ProductoCatalogo();
        ProductoCatalogo pNuevo = new ProductoCatalogo();
        pNuevo.setNombre("Nuevo Nombre");

        when(productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(1L, 1L)).thenReturn(Optional.of(pActual));

        int res = productoCatalogoService.actualizarProducto(1L, 1L, pNuevo);
        
        assertEquals(0, res);
        assertEquals("Nuevo Nombre", pActual.getNombre());
        verify(productoCatalogoRepository, times(1)).save(pActual);
    }

    @Test
    void cambiarVisibilidad_NoEncontrado() {
        when(productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(1L, 1L)).thenReturn(Optional.empty());

        int res = productoCatalogoService.cambiarVisibilidad(1L, 1L, true);
        
        assertEquals(2, res);
    }

    @Test
    void cambiarVisibilidad_ExitoVisible() {
        ProductoCatalogo p = new ProductoCatalogo();

        when(productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(1L, 1L)).thenReturn(Optional.of(p));

        int res = productoCatalogoService.cambiarVisibilidad(1L, 1L, true);
        
        assertEquals(0, res);
        assertTrue(p.isVisible());
    }

    @Test
    void cambiarVisibilidad_ExitoOculto() {
        ProductoCatalogo p = new ProductoCatalogo();
        when(productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(1L, 1L))
            .thenReturn(Optional.of(p));

        int res = productoCatalogoService.cambiarVisibilidad(1L, 1L, false);
        
        assertEquals(1, res);
        assertFalse(p.isVisible());
    }

    @Test
    void eliminarProducto_NoEncontrado() {
        when(productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(1L, 1L))
            .thenReturn(Optional.empty());

        int res = productoCatalogoService.eliminarProducto(1L, 1L);
        
        assertEquals(1, res);
    }

    @Test
    void eliminarProducto_Exito() {
        ProductoCatalogo p = new ProductoCatalogo();
        when(productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(1L, 1L))
            .thenReturn(Optional.of(p));

        int res = productoCatalogoService.eliminarProducto(1L, 1L);
        
        assertEquals(0, res);
        verify(productoCatalogoRepository, times(1)).delete(p);
    }

    // --- TESTS DE EXCEPCIONES Y DTO ---

    @Test
    void obtenerDetalleProducto_NoEncontradoCatalogo() {
        when(productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(1L, 1L))
            .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            productoCatalogoService.obtenerDetalleProducto(1L, 1L);
        });
        
        assertEquals("Producto no encontrado en el catálogo indicado", exception.getMessage());
    }

    @Test
    void obtenerDetalleProducto_InventarioNull() {
        ProductoCatalogo p = crearProductoMockParaRestTemplate();
        when(productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(1L, 1L))
            .thenReturn(Optional.of(p));
            
        when(restTemplate.getForEntity(anyString(), eq(InventarioProductoDTO.class)))
            .thenReturn(ResponseEntity.ok(null));

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            productoCatalogoService.obtenerDetalleProducto(1L, 1L);
        });
        
        assertEquals("Inventario no entregó información del producto", exception.getMessage());
    }

    @Test
    void obtenerDetalleProducto_Exito() {
        ProductoCatalogo p = crearProductoMockParaRestTemplate();
        when(productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(1L, 1L))
            .thenReturn(Optional.of(p));
            
        InventarioProductoDTO inv = new InventarioProductoDTO();
        inv.setStockActual(10);
        inv.setEstadoProd("DISPONIBLE");

        when(restTemplate.getForEntity(anyString(), eq(InventarioProductoDTO.class)))
            .thenReturn(ResponseEntity.ok(inv));

        DetalleProductoDTO detalle = productoCatalogoService.obtenerDetalleProducto(1L, 1L);
        
        assertNotNull(detalle);
        assertEquals(10, detalle.getStockDisponible());
    }

    @Test
    void obtenerDetalleProducto_NotFoundHttpClientError() {
        ProductoCatalogo p = crearProductoMockParaRestTemplate();
        when(productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(1L, 1L))
            .thenReturn(Optional.of(p));
            
        when(restTemplate.getForEntity(anyString(), eq(InventarioProductoDTO.class)))
            .thenThrow(mock(HttpClientErrorException.NotFound.class));

        assertThrows(HttpClientErrorException.NotFound.class, () -> {
            productoCatalogoService.obtenerDetalleProducto(1L, 1L);
        });
    }

    @Test
    void obtenerDetalleProducto_RestClientException() {
        ProductoCatalogo p = crearProductoMockParaRestTemplate();
        when(productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(1L, 1L))
            .thenReturn(Optional.of(p));
            
        when(restTemplate.getForEntity(anyString(), eq(InventarioProductoDTO.class)))
            .thenThrow(new RestClientException("Error de conexión"));

        assertThrows(RestClientException.class, () -> {
            productoCatalogoService.obtenerDetalleProducto(1L, 1L);
        });
    }

    @Test
    void obtenerDetalleProducto_DisponibleTrue_CuandoVisibleYStockMayorACero() {
        ProductoCatalogo p = crearProductoMockParaRestTemplate();
        p.setVisible(true);

        InventarioProductoDTO inv = new InventarioProductoDTO();
        inv.setStockActual(5);
        inv.setEstadoProd("DISPONIBLE");

        when(productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(1L, 1L)).thenReturn(Optional.of(p));
        when(restTemplate.getForEntity(anyString(), eq(InventarioProductoDTO.class))).thenReturn(ResponseEntity.ok(inv));

        DetalleProductoDTO detalle = productoCatalogoService.obtenerDetalleProducto(1L, 1L);
        
        assertTrue(detalle.isDisponible());
    }

    @Test
    void obtenerDetalleProducto_DisponibleFalse_CuandoVisiblePeroSinStock() {
        ProductoCatalogo p = crearProductoMockParaRestTemplate();
        p.setVisible(true); 

        InventarioProductoDTO inv = new InventarioProductoDTO();
        inv.setStockActual(0); 
        inv.setEstadoProd("AGOTADO");

        when(productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(1L, 1L)).thenReturn(Optional.of(p));
        when(restTemplate.getForEntity(anyString(), eq(InventarioProductoDTO.class))).thenReturn(ResponseEntity.ok(inv));

        DetalleProductoDTO detalle = productoCatalogoService.obtenerDetalleProducto(1L, 1L);
        
        assertFalse(detalle.isDisponible());
    }

    @Test
    void obtenerDetalleProducto_DisponibleFalse_CuandoConStockPeroNoVisible() {
        ProductoCatalogo p = crearProductoMockParaRestTemplate();
        p.setVisible(false); 
        
        InventarioProductoDTO inv = new InventarioProductoDTO();
        inv.setStockActual(10); 
        inv.setEstadoProd("DISPONIBLE");
        
        when(productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(1L, 1L)).thenReturn(Optional.of(p));
        when(restTemplate.getForEntity(anyString(), eq(InventarioProductoDTO.class))).thenReturn(ResponseEntity.ok(inv));

        DetalleProductoDTO detalle = productoCatalogoService.obtenerDetalleProducto(1L, 1L);
        
        assertFalse(detalle.isDisponible());
    }
    
    private ProductoCatalogo crearProductoMockParaRestTemplate() {
        Catalogo c = new Catalogo();
        c.setIdInventario(100L);
        Categoria cat = new Categoria();
        cat.setNombre("CategoriaTest");
        
        ProductoCatalogo p = new ProductoCatalogo();
        p.setIdProductoCatalogo(1L);
        p.setIdProductoInventario(200L);
        p.setCatalogo(c);
        p.setCategoria(cat);
        p.setNombre("Prod");
        p.setVisible(true);
        return p;
    }
}