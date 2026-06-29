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

import duoc.rocio.catalogo.model.Categoria;
import duoc.rocio.catalogo.repository.CategoriaRepository;

public class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void obtenerCategorias_ListaLlena() {
        Categoria c1 = new Categoria(1L, "Electrónica", "Aparatos electrónicos");
        Categoria c2 = new Categoria(2L, "Hogar", "Cosas de casa");
        
        when(categoriaRepository.findAll()).thenReturn(List.of(c1, c2));

        List<Categoria> resultado = categoriaService.obtenerCategorias();

        assertEquals(2, resultado.size());
        verify(categoriaRepository, times(1)).findAll();
    }

    @Test
    void obtenerCategorias_ListaVacia() {
        when(categoriaRepository.findAll()).thenReturn(new ArrayList<>());

        List<Categoria> resultado = categoriaService.obtenerCategorias();

        assertTrue(resultado.isEmpty());
        verify(categoriaRepository, times(1)).findAll();
    }

    @Test
    void obtenerCategoriaPorId_Existe() {
        Categoria c1 = new Categoria(1L, "Electrónica", "Aparatos");
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(c1));

        Optional<Categoria> resultado = categoriaService.obtenerCategoriaPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals("Electrónica", resultado.get().getNombre());
    }

    @Test
    void obtenerCategoriaPorId_NoExiste() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Categoria> resultado = categoriaService.obtenerCategoriaPorId(99L);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void buscarPorNombre_Encontrados() {
        Categoria c1 = new Categoria(1L, "Mascotas", "Para los regalones");
        when(categoriaRepository.findByNombreContainingIgnoreCase("Mascotas")).thenReturn(List.of(c1));

        List<Categoria> resultado = categoriaService.buscarPorNombre("Mascotas");

        assertEquals(1, resultado.size());
        assertEquals("Mascotas", resultado.get(0).getNombre());
    }

    @Test
    void guardarCategoria_NombreOcupado() {
        Categoria c = new Categoria(null, "Deportes", "Artículos deportivos");

        when(categoriaRepository.existsByNombreIgnoreCase("Deportes")).thenReturn(true);

        int resultado = categoriaService.guardarCategoria(c);

        assertEquals(1, resultado);
        verify(categoriaRepository, times(0)).save(any());
    }

    @Test
    void guardarCategoria_Exito() {
        Categoria c = new Categoria(null, "Deportes", "Artículos deportivos");

        when(categoriaRepository.existsByNombreIgnoreCase("Deportes")).thenReturn(false);

        int resultado = categoriaService.guardarCategoria(c);

        assertEquals(0, resultado);
        verify(categoriaRepository, times(1)).save(c);
    }

    @Test
    void actualizarCategoria_NoEncontrada() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        int resultado = categoriaService.actualizarCategoria(99L, new Categoria());

        assertEquals(1, resultado);
        verify(categoriaRepository, times(0)).save(any());
    }

    @Test
    void actualizarCategoria_NombreDuplicado() {
        Categoria original = new Categoria(1L, "Juguetes", "Juegos de mesa");
        Categoria actualizada = new Categoria(null, "Niños", "Cosas de niños");

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(original));
        // Simulamos que el nuevo nombre "Niños" ya lo está usando otra categoría en la BD
        when(categoriaRepository.existsByNombreIgnoreCase("Niños")).thenReturn(true);

        int resultado = categoriaService.actualizarCategoria(1L, actualizada);

        assertEquals(2, resultado);
        verify(categoriaRepository, times(0)).save(any());
    }

    @Test
    void actualizarCategoria_MismoNombre_Exito() {
        Categoria original = new Categoria(1L, "Deportes", "Descripción antigua");
        // Se envía a actualizar con el mismo nombre (incluso ignorando mayúsculas/minúsculas)
        Categoria actualizada = new Categoria(null, "deportes", "Descripción completamente nueva"); 

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(original));

        // Act
        int resultado = categoriaService.actualizarCategoria(1L, actualizada);

        // Assert
        assertEquals(0, resultado);
        assertEquals("Descripción completamente nueva", original.getDescripcion());
        
        // Verificamos que se haya guardado
        verify(categoriaRepository, times(1)).save(original);
        
        // Verificamos estrictamente que la consulta a la BD por el nombre NUNCA se llamó
        // debido a que la condición del nombre igual hizo corto-circuito en el IF.
        verify(categoriaRepository, times(0)).existsByNombreIgnoreCase(any());
    }

    @Test
    void actualizarCategoria_Exito() {
        Categoria original = new Categoria(1L, "Juguetes", "Juegos de mesa");
        Categoria actualizada = new Categoria(null, "Juguetería", "Todo tipo de juegos");

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(original));
        // Simulamos que el nuevo nombre está disponible
        when(categoriaRepository.existsByNombreIgnoreCase("Juguetería")).thenReturn(false);

        int resultado = categoriaService.actualizarCategoria(1L, actualizada);

        assertEquals(0, resultado);
        assertEquals("Juguetería", original.getNombre());
        assertEquals("Todo tipo de juegos", original.getDescripcion());
        verify(categoriaRepository, times(1)).save(original);
    }

    @Test
    void eliminarCategoria_NoEncontrada() {
        when(categoriaRepository.existsById(99L)).thenReturn(false);

        int resultado = categoriaService.eliminarCategoria(99L);

        assertEquals(1, resultado);
        verify(categoriaRepository, times(0)).deleteById(anyLong());
    }

    @Test
    void eliminarCategoria_Exito() {
        when(categoriaRepository.existsById(1L)).thenReturn(true);

        int resultado = categoriaService.eliminarCategoria(1L);

        assertEquals(0, resultado);
        verify(categoriaRepository, times(1)).deleteById(1L);
    }
}