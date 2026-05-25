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
    public ResponseEntity<?> obtenerCatalogos() {

        List<Catalogo> catalogos = catalogoService.obtenerCatalogos();

        if (catalogos.isEmpty()) {
            return ResponseEntity.status(200).body("No existen catálogos registrados");
        }

        return ResponseEntity.status(200).body(catalogos);
    }

    // Obtiene un catálogo por id
    @GetMapping("/{idCatalogo}")
    public ResponseEntity<?> obtenerCatalogoPorId(@PathVariable Long idCatalogo) {

        Optional<Catalogo> catalogo = catalogoService.obtenerCatalogoPorId(idCatalogo);

        if (catalogo.isPresent()) {
            return ResponseEntity.status(200).body(catalogo.get());
        }

        return ResponseEntity.status(404).body("Catálogo no encontrado");
    }

    //Obtiene el catálogo de una tienda específica
    @GetMapping("/tienda/{idTienda}")
    public ResponseEntity<?> obtenerCatalogoPorTienda(@PathVariable Long idTienda) {

        Optional<Catalogo> catalogo = catalogoService.obtenerCatalogoPorTienda(idTienda);

        if (catalogo.isPresent()) {
            return ResponseEntity.status(200).body(catalogo.get());
        }

        return ResponseEntity.status(404).body("No se encontró catálogo para la tienda indicada");
    }

    //Obtiene el catálogo asociado a un inventario
    @GetMapping("/inventario/{idInventario}")
    public ResponseEntity<?> obtenerCatalogoPorInventario(@PathVariable Long idInventario) {

        Optional<Catalogo> catalogo = catalogoService.obtenerCatalogoPorInventario(idInventario);

        if (catalogo.isPresent()) {
            return ResponseEntity.status(200).body(catalogo.get());
        }

        return ResponseEntity.status(404).body("No se encontró catálogo para el inventario indicado");
    }

    // Busca catálogos por nombre
    @GetMapping("/buscar")
    public ResponseEntity<?> buscarPorNombre(@RequestParam String nombre) {

        List<Catalogo> catalogos = catalogoService.buscarPorNombre(nombre);

        if (catalogos.isEmpty()) {
            return ResponseEntity.status(200).body("No se encontraron catálogos con ese nombre");
        }

        return ResponseEntity.status(200).body(catalogos);
    }

    // Busca catálogos que estén activos o inactivos
    @GetMapping("/estado")
    public ResponseEntity<?> buscarPorEstado(@RequestParam boolean activo) {

        List<Catalogo> catalogos = catalogoService.buscarPorEstado(activo);

        if (catalogos.isEmpty()) {
            return ResponseEntity.status(200).body("No existen catálogos con el estado solicitado");
        }

        return ResponseEntity.status(200).body(catalogos);
    }

    // Guardar un nuevo catálogo
    @PostMapping
    public ResponseEntity<String> guardarCatalogo(@Valid @RequestBody Catalogo catalogoNuevo) {

        return catalogoService.guardarCatalogo(catalogoNuevo);
    }

    // Actualizar un catálogo
    @PutMapping("/{idCatalogo}")
    public ResponseEntity<String> actualizarCatalogo(@PathVariable Long idCatalogo, @Valid @RequestBody Catalogo catalogoActualizado) {

        return catalogoService.actualizarCatalogo(idCatalogo, catalogoActualizado);
    }

    // Activa o desactiva catálogos
    @PutMapping("/{idCatalogo}/estado")
    public ResponseEntity<String> cambiarEstadoCatalogo(@PathVariable Long idCatalogo, @RequestParam boolean activo) {

        return catalogoService.cambiarEstadoCatalogo(idCatalogo, activo);
    }

    // Eliminar catálogo
    @DeleteMapping("/{idCatalogo}")
    public ResponseEntity<String> eliminarCatalogo(@PathVariable Long idCatalogo) {

        return catalogoService.eliminarCatalogo(idCatalogo);
    }
}