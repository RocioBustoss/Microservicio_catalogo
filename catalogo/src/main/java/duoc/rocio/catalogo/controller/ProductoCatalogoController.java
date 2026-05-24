package duoc.rocio.catalogo.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import duoc.rocio.catalogo.model.ProductoCatalogo;
import duoc.rocio.catalogo.service.ProductoCatalogoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ecomarket/v1/catalogos/{idCatalogo}/productos")
public class ProductoCatalogoController {

    @Autowired
    private ProductoCatalogoService productoCatalogoService;

    // Obtiene todos los productos del catálogo para administración
    @GetMapping("/admin")
    public ResponseEntity<?> obtenerProductosPorCatalogo(@PathVariable Long idCatalogo) {

        List<ProductoCatalogo> productos = productoCatalogoService.obtenerProductosPorCatalogo(idCatalogo);

        if (productos.isEmpty()) {
            return ResponseEntity.status(200).body("El catálogo no contiene productos");
        }

        return ResponseEntity.status(200).body(productos);
    }

    // Obtiene los productos visibles para clientes
    @GetMapping
    public ResponseEntity<?> obtenerProductosVisibles(@PathVariable Long idCatalogo) {

        List<ProductoCatalogo> productos = productoCatalogoService.obtenerProductosVisibles(idCatalogo);

        if (productos.isEmpty()) {
            return ResponseEntity.status(200).body("No existen productos visibles en el catálogo");
        }

        return ResponseEntity.status(200).body(productos);
    }

    // Obtener producto por id dentro de un catálogo
    @GetMapping("/{idProductoCatalogo}")
    public ResponseEntity<?> obtenerProductoPorId(@PathVariable Long idCatalogo, @PathVariable Long idProductoCatalogo) {

        return productoCatalogoService.obtenerProductoPorId(idCatalogo, idProductoCatalogo);
    }

    // Agregar producto al catálogo asignando su categoría
    @PostMapping("/categoria/{idCategoria}")
    public ResponseEntity<String> agregarProducto(@PathVariable Long idCatalogo, @PathVariable Long idCategoria, @Valid @RequestBody ProductoCatalogo productoNuevo) {

        return productoCatalogoService.agregarProducto(idCatalogo, idCategoria, productoNuevo);
    }

    // Buscar productos por nombre, que sean visibles.
    @GetMapping("/buscar")
    public ResponseEntity<?> buscarPorNombre(@PathVariable Long idCatalogo, @RequestParam String nombre) {

        List<ProductoCatalogo> productos = productoCatalogoService.buscarPorNombre(idCatalogo, nombre);

        if (productos.isEmpty()) {
            return ResponseEntity.status(200).body("No se encontraron productos con ese nombre");
        }

        return ResponseEntity.status(200).body(productos);
    }

    // Filtra productos visibles por categoría
    @GetMapping("/categoria/{idCategoria}")
    public ResponseEntity<?> filtrarPorCategoria(@PathVariable Long idCatalogo, @PathVariable Long idCategoria) {

        List<ProductoCatalogo> productos = productoCatalogoService.filtrarPorCategoria(idCatalogo, idCategoria);

        if (productos.isEmpty()) {
            return ResponseEntity.status(200).body("No existen productos visibles en esa categoría");
        }

        return ResponseEntity.status(200).body(productos);
    }

    // Filtrar productos visibles por rango de precio
    @GetMapping("/precio")
    public ResponseEntity<?> filtrarPorPrecio(@PathVariable Long idCatalogo, @RequestParam BigDecimal min, @RequestParam BigDecimal max) {

        List<ProductoCatalogo> productos = productoCatalogoService.filtrarPorPrecio(idCatalogo, min, max);

        if (productos.isEmpty()) {
            return ResponseEntity.status(200).body("No existen productos dentro del rango de precio");
        }

        return ResponseEntity.status(200).body(productos);
    }

    // Actualizar datos de un producto
    @PutMapping("/{idProductoCatalogo}")
    public ResponseEntity<String> actualizarProducto(@PathVariable Long idCatalogo, @PathVariable Long idProductoCatalogo, @Valid @RequestBody ProductoCatalogo productoActualizado) {

        return productoCatalogoService.actualizarProducto(idCatalogo, idProductoCatalogo, productoActualizado);
    }

    // Publicar u ocultar producto
    @PutMapping("/{idProductoCatalogo}/visibilidad")
    public ResponseEntity<String> cambiarVisibilidad(@PathVariable Long idCatalogo, @PathVariable Long idProductoCatalogo, @RequestParam boolean visible) {

        return productoCatalogoService.cambiarVisibilidad(idCatalogo, idProductoCatalogo, visible);
    }

    // Elimina producto del catálogo
    @DeleteMapping("/{idProductoCatalogo}")
    public ResponseEntity<String> eliminarProducto(@PathVariable Long idCatalogo, @PathVariable Long idProductoCatalogo) {

        return productoCatalogoService.eliminarProducto(idCatalogo, idProductoCatalogo);
    }

    //Consulta detalle del producto con datos obtenidos desde Inventario
    @GetMapping("/{idProductoCatalogo}/detalle")
    public ResponseEntity<?> obtenerDetalleProducto(@PathVariable Long idCatalogo, @PathVariable Long idProductoCatalogo) {
        return productoCatalogoService.obtenerDetalleProducto(idCatalogo, idProductoCatalogo);
    }
}