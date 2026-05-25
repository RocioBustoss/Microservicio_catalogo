package duoc.rocio.catalogo.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import duoc.rocio.catalogo.model.Categoria;
import duoc.rocio.catalogo.service.CategoriaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ecomarket/v1/categorias")
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    // Obtiene todas las categorías
    @GetMapping
    public ResponseEntity<?> obtenerCategorias() {

        List<Categoria> categorias = categoriaService.obtenerCategorias();

        if (categorias.isEmpty()) {
            return ResponseEntity.status(200).body("No existen categorías registradas");
        }

        return ResponseEntity.status(200).body(categorias);
    }

    // Obtiene categoría por id
    @GetMapping("/{idCategoria}")
    public ResponseEntity<?> obtenerCategoriaPorId(@PathVariable Long idCategoria) {

        Optional<Categoria> categoria = categoriaService.obtenerCategoriaPorId(idCategoria);

        if (categoria.isPresent()) {
            return ResponseEntity.status(200).body(categoria.get());
        }

        return ResponseEntity.status(404).body("Categoría no encontrada");
    }

    // Busca categorías por nombre
    @GetMapping("/buscar")
    public ResponseEntity<?> buscarPorNombre(
            @RequestParam String nombre) {

        List<Categoria> categorias = categoriaService.buscarPorNombre(nombre);

        if (categorias.isEmpty()) {
            return ResponseEntity.status(200).body("No existen categorías con el nombre solicitado");
        }

        return ResponseEntity.status(200).body(categorias);
    }

    // Gaurda una nueva categoría
    @PostMapping
    public ResponseEntity<String> guardarCategoria(@Valid @RequestBody Categoria categoriaNueva) {
        return categoriaService.guardarCategoria(categoriaNueva);
    }

    // Actualiza una categoría
    @PutMapping("/{idCategoria}")
    public ResponseEntity<String> actualizarCategoria(@PathVariable Long idCategoria, @Valid @RequestBody Categoria categoriaActualizada) {

        return categoriaService.actualizarCategoria(idCategoria, categoriaActualizada);
    }

    // Elimina una categoría
    @DeleteMapping("/{idCategoria}")
    public ResponseEntity<String> eliminarCategoria(@PathVariable Long idCategoria) {

        return categoriaService.eliminarCategoria(idCategoria);
    }
}