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
    public ResponseEntity<List<Categoria>> obtenerCategorias() {
        return ResponseEntity.ok(categoriaService.obtenerCategorias());
    }

    // Obtiene categoría por id
    @GetMapping("/{idCategoria}")
    public ResponseEntity<?> obtenerCategoriaPorId(@PathVariable Long idCategoria) {
        Optional<Categoria> categoria = categoriaService.obtenerCategoriaPorId(idCategoria);

        if (categoria.isPresent()) {
            return ResponseEntity.ok(categoria.get());
        }

        return ResponseEntity.status(404).body("Categoría no encontrada");
    }

    // Busca categorías por nombre
    @GetMapping("/buscar")
    public ResponseEntity<List<Categoria>> buscarPorNombre(@RequestParam String nombre) {
        return ResponseEntity.ok(categoriaService.buscarPorNombre(nombre));
    }

    // Guarda una nueva categoría
    @PostMapping
    public ResponseEntity<String> guardarCategoria(@Valid @RequestBody Categoria categoriaNueva) {
        int res = categoriaService.guardarCategoria(categoriaNueva);

        if (res == 0) return ResponseEntity.status(201).body("Categoría registrada correctamente");
        if (res == 1) return ResponseEntity.status(409).body("La categoría ya existe");

        return ResponseEntity.internalServerError().build();
    }

    // Actualiza una categoría
    @PutMapping("/{idCategoria}")
    public ResponseEntity<String> actualizarCategoria(@PathVariable Long idCategoria, @Valid @RequestBody Categoria categoriaActualizada) {
        int res = categoriaService.actualizarCategoria(idCategoria, categoriaActualizada);

        if (res == 0) return ResponseEntity.ok("Categoría actualizada correctamente");
        if (res == 1) return ResponseEntity.status(404).body("Categoría no encontrada");
        if (res == 2) return ResponseEntity.status(409).body("Ya existe otra categoría con ese nombre");

        return ResponseEntity.internalServerError().build();
    }

    // Elimina una categoría
    @DeleteMapping("/{idCategoria}")
    public ResponseEntity<String> eliminarCategoria(@PathVariable Long idCategoria) {
        int res = categoriaService.eliminarCategoria(idCategoria);

        if (res == 0) return ResponseEntity.ok("Categoría eliminada correctamente");
        if (res == 1) return ResponseEntity.status(404).body("Categoría no encontrada");

        return ResponseEntity.internalServerError().build();
    }
}