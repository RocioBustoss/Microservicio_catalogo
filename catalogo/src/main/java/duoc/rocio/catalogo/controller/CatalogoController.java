package duoc.rocio.catalogo.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import duoc.rocio.catalogo.model.Catalogo;
import duoc.rocio.catalogo.service.CatalogoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ecomarket/v1/catalogos")
public class CatalogoController {

    @Autowired
    private CatalogoService catalogoService;

    // Obtiene todos los catalogos
    @GetMapping
    public ResponseEntity<List<Catalogo>> obtenerCatalogos() {
        return ResponseEntity.ok(catalogoService.obtenerCatalogos());
    }

    // Obtiene un catálogo por id
    @GetMapping("/{idCatalogo}")
    public ResponseEntity<?> obtenerCatalogoPorId(@PathVariable Long idCatalogo) {
        Optional<Catalogo> catalogo = catalogoService.obtenerCatalogoPorId(idCatalogo);

        if (catalogo.isPresent()) {
            return ResponseEntity.ok(catalogo.get());
        }
        return ResponseEntity.status(404).body("Catálogo no encontrado");
    }

    // Obtiene el catálogo de una tienda específica
    @GetMapping("/tienda/{idTienda}")
    public ResponseEntity<?> obtenerCatalogoPorTienda(@PathVariable Long idTienda) {
        Optional<Catalogo> catalogo = catalogoService.obtenerCatalogoPorTienda(idTienda);

        if (catalogo.isPresent()) {
            return ResponseEntity.ok(catalogo.get());
        }
        return ResponseEntity.status(404).body("No se encontró catálogo para la tienda indicada");
    }

    // Obtiene el catálogo asociado a un inventario
    @GetMapping("/inventario/{idInventario}")
    public ResponseEntity<?> obtenerCatalogoPorInventario(@PathVariable Long idInventario) {
        Optional<Catalogo> catalogo = catalogoService.obtenerCatalogoPorInventario(idInventario);

        if (catalogo.isPresent()) {
            return ResponseEntity.ok(catalogo.get());
        }
        return ResponseEntity.status(404).body("No se encontró catálogo para el inventario indicado");
    }

    // Busca catálogos por nombre
    @GetMapping("/buscar")
    public ResponseEntity<List<Catalogo>> buscarPorNombre(@RequestParam String nombre) {
        return ResponseEntity.ok(catalogoService.buscarPorNombre(nombre));
    }

    // Busca catálogos que estén activos o inactivos
    @GetMapping("/estado")
    public ResponseEntity<List<Catalogo>> buscarPorEstado(@RequestParam boolean activo) {
        return ResponseEntity.ok(catalogoService.buscarPorEstado(activo));
    }

    // Guardar un nuevo catálogo
    @PostMapping
    public ResponseEntity<String> guardarCatalogo(@Valid @RequestBody Catalogo catalogoNuevo) {
        int res = catalogoService.guardarCatalogo(catalogoNuevo);

        if (res == 0) return ResponseEntity.status(201).body("Catálogo registrado correctamente");
        if (res == 1) return ResponseEntity.status(409).body("La tienda ya tiene un catálogo registrado");
        if (res == 2) return ResponseEntity.status(409).body("El inventario ya se encuentra asociado a otro catálogo");

        return ResponseEntity.internalServerError().build();
    }

    // Actualizar un catálogo
    @PutMapping("/{idCatalogo}")
    public ResponseEntity<String> actualizarCatalogo(@PathVariable Long idCatalogo, @Valid @RequestBody Catalogo catalogoActualizado) {
        int res = catalogoService.actualizarCatalogo(idCatalogo, catalogoActualizado);

        if (res == 0) return ResponseEntity.ok("Catálogo actualizado correctamente");
        if (res == 1) return ResponseEntity.status(404).body("Catálogo no encontrado");

        return ResponseEntity.internalServerError().build();
    }

    // Activa o desactiva catálogos
    @PutMapping("/{idCatalogo}/estado")
    public ResponseEntity<String> cambiarEstadoCatalogo(@PathVariable Long idCatalogo, @RequestParam boolean activo) {
        int res = catalogoService.cambiarEstadoCatalogo(idCatalogo, activo);

        if (res == 0) {
            String mensaje = activo ? "Catálogo activado correctamente" : "Catálogo desactivado correctamente";
            return ResponseEntity.ok(mensaje);
        }
        if (res == 1) return ResponseEntity.status(404).body("Catálogo no encontrado");

        return ResponseEntity.internalServerError().build();
    }

    // Eliminar catálogo
    @DeleteMapping("/{idCatalogo}")
    public ResponseEntity<String> eliminarCatalogo(@PathVariable Long idCatalogo) {
        int res = catalogoService.eliminarCatalogo(idCatalogo);

        if (res == 0) return ResponseEntity.ok("Catálogo eliminado correctamente");
        if (res == 1) return ResponseEntity.status(404).body("Catálogo no encontrado");

        return ResponseEntity.internalServerError().build();
    }
}