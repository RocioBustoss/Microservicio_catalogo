package duoc.rocio.catalogo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import duoc.rocio.catalogo.model.Catalogo;
import duoc.rocio.catalogo.repository.CatalogoRepository;

public class CatalogoServiceTest {

    @Mock
    private CatalogoRepository catalogoRepository;

    @InjectMocks
    private CatalogoService catalogoService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void obtenerCatalogos_ListaLlena() {
        Catalogo c1 = new Catalogo(1L, 1L, 1L, "Cat 1", "Desc", true);
        Catalogo c2 = new Catalogo(2L, 2L, 2L, "Cat 2", "Desc", true);
        
        when(catalogoRepository.findAll()).thenReturn(List.of(c1, c2));

        List<Catalogo> resultado = catalogoService.obtenerCatalogos();

        assertEquals(2, resultado.size());
        verify(catalogoRepository, times(1)).findAll();
    }

    @Test
    void obtenerCatalogos_ListaVacia() {
        when(catalogoRepository.findAll()).thenReturn(new ArrayList<>());

        List<Catalogo> resultado = catalogoService.obtenerCatalogos();

        assertTrue(resultado.isEmpty());
        verify(catalogoRepository, times(1)).findAll();
    }

    @Test
    void obtenerCatalogoPorId_Existe() {
        Catalogo c1 = new Catalogo(1L, 1L, 1L, "Cat 1", "Desc", true);
        when(catalogoRepository.findById(1L)).thenReturn(Optional.of(c1));

        Optional<Catalogo> resultado = catalogoService.obtenerCatalogoPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals("Cat 1", resultado.get().getNombre());
    }

    @Test
    void obtenerCatalogoPorId_NoExiste() {
        when(catalogoRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Catalogo> resultado = catalogoService.obtenerCatalogoPorId(99L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void obtenerCatalogoPorTienda_Existe() {
        Catalogo c1 = new Catalogo(1L, 10L, 1L, "Cat Tienda", "Desc", true);
        when(catalogoRepository.findByIdTienda(10L)).thenReturn(Optional.of(c1));

        Optional<Catalogo> resultado = catalogoService.obtenerCatalogoPorTienda(10L);

        assertTrue(resultado.isPresent());
        assertEquals(10L, resultado.get().getIdTienda());
    }

    @Test
    void obtenerCatalogoPorTienda_NoExiste() {
        when(catalogoRepository.findByIdTienda(99L)).thenReturn(Optional.empty());

        Optional<Catalogo> resultado = catalogoService.obtenerCatalogoPorTienda(99L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void obtenerCatalogoPorInventario_Existe() {
        Catalogo c1 = new Catalogo(1L, 1L, 20L, "Cat Inv", "Desc", true);
        when(catalogoRepository.findByIdInventario(20L)).thenReturn(Optional.of(c1));

        Optional<Catalogo> resultado = catalogoService.obtenerCatalogoPorInventario(20L);

        assertTrue(resultado.isPresent());
        assertEquals(20L, resultado.get().getIdInventario());
    }

    @Test
    void obtenerCatalogoPorInventario_NoExiste() {
        when(catalogoRepository.findByIdInventario(99L)).thenReturn(Optional.empty());

        Optional<Catalogo> resultado = catalogoService.obtenerCatalogoPorInventario(99L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void buscarPorNombre_Encontrados() {
        Catalogo c1 = new Catalogo(1L, 1L, 1L, "Primavera", "Desc", true);
        when(catalogoRepository.findByNombreContainingIgnoreCase("Primavera")).thenReturn(List.of(c1));

        List<Catalogo> resultado = catalogoService.buscarPorNombre("Primavera");

        assertEquals(1, resultado.size());
        assertEquals("Primavera", resultado.get(0).getNombre());
    }

    @Test
    void buscarPorEstado_Encontrados() {
        Catalogo c1 = new Catalogo(1L, 1L, 1L, "Cat", "Desc", true);
        when(catalogoRepository.findByActivo(true)).thenReturn(List.of(c1));

        List<Catalogo> resultado = catalogoService.buscarPorEstado(true);

        assertEquals(1, resultado.size());
        assertTrue(resultado.get(0).isActivo());
    }

    @Test
    void guardarCatalogo_TiendaOcupada() {
        Catalogo c = new Catalogo();
        c.setIdTienda(1L);

        when(catalogoRepository.existsByIdTienda(1L)).thenReturn(true);

        int resultado = catalogoService.guardarCatalogo(c);

        assertEquals(1, resultado);
        verify(catalogoRepository, times(0)).save(any());
    }

    @Test
    void guardarCatalogo_InventarioOcupado() {
        Catalogo c = new Catalogo();
        c.setIdTienda(1L);
        c.setIdInventario(5L);

        when(catalogoRepository.existsByIdTienda(1L)).thenReturn(false);
        when(catalogoRepository.existsByIdInventario(5L)).thenReturn(true);

        int resultado = catalogoService.guardarCatalogo(c);

        assertEquals(2, resultado);
        verify(catalogoRepository, times(0)).save(any());
    }

    @Test
    void guardarCatalogo_Exito() {
        Catalogo c = new Catalogo();
        c.setIdTienda(1L);
        c.setIdInventario(5L);

        when(catalogoRepository.existsByIdTienda(1L)).thenReturn(false);
        when(catalogoRepository.existsByIdInventario(5L)).thenReturn(false);

        int resultado = catalogoService.guardarCatalogo(c);

        assertEquals(0, resultado);
        verify(catalogoRepository, times(1)).save(c);
    }

    @Test
    void actualizarCatalogo_NoEncontrado() {
        when(catalogoRepository.findById(99L)).thenReturn(Optional.empty());

        int resultado = catalogoService.actualizarCatalogo(99L, new Catalogo());

        assertEquals(1, resultado);
        verify(catalogoRepository, times(0)).save(any());
    }

    @Test
    void actualizarCatalogo_Exito() {
        Catalogo original = new Catalogo(1L, 1L, 1L, "Viejo", "Desc", true);
        Catalogo actualizado = new Catalogo();
        actualizado.setNombre("Nuevo");
        actualizado.setDescripcion("Nueva desc");
        actualizado.setActivo(false);

        when(catalogoRepository.findById(1L)).thenReturn(Optional.of(original));

        int resultado = catalogoService.actualizarCatalogo(1L, actualizado);

        assertEquals(0, resultado);
        assertEquals("Nuevo", original.getNombre());
        assertEquals(false, original.isActivo());
        verify(catalogoRepository, times(1)).save(original);
    }

    
    @Test
    void cambiarEstadoCatalogo_NoEncontrado() {
        when(catalogoRepository.findById(99L)).thenReturn(Optional.empty());

        int resultado = catalogoService.cambiarEstadoCatalogo(99L, false);

        assertEquals(1, resultado);
        verify(catalogoRepository, times(0)).save(any());
    }

    @Test
    void cambiarEstadoCatalogo_Exito() {
        Catalogo c = new Catalogo();
        c.setActivo(true);
        when(catalogoRepository.findById(1L)).thenReturn(Optional.of(c));

        int resultado = catalogoService.cambiarEstadoCatalogo(1L, false);

        assertEquals(0, resultado);
        assertEquals(false, c.isActivo());
        verify(catalogoRepository, times(1)).save(c);
    }

    
    @Test
    void eliminarCatalogo_NoEncontrado() {
        when(catalogoRepository.existsById(99L)).thenReturn(false);

        int resultado = catalogoService.eliminarCatalogo(99L);

        assertEquals(1, resultado);
        verify(catalogoRepository, times(0)).deleteById(anyLong());
    }

    @Test
    void eliminarCatalogo_Exito() {
        when(catalogoRepository.existsById(1L)).thenReturn(true);

        int resultado = catalogoService.eliminarCatalogo(1L);

        assertEquals(0, resultado);
        verify(catalogoRepository, times(1)).deleteById(1L);
    }
}