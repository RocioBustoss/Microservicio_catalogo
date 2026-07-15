package duoc.rocio.catalogo.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import duoc.rocio.catalogo.dto.DetalleProductoDTO;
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
        Optional<ProductoCatalogo> producto = productoCatalogoService.obtenerProductoPorId(idCatalogo, idProductoCatalogo);

        if (producto.isEmpty()) {
            return ResponseEntity.status(404).body("Producto no encontrado en el catálogo indicado");
        }
        return ResponseEntity.status(200).body(producto.get());
    }

    // Agregar producto al catálogo asignando su categoría
    @PostMapping("/categoria/{idCategoria}")
    public ResponseEntity<String> agregarProducto(@PathVariable Long idCatalogo, @PathVariable Long idCategoria, @Valid @RequestBody ProductoCatalogo productoNuevo) {
        int res = productoCatalogoService.agregarProducto(idCatalogo, idCategoria, productoNuevo);

        if (res == 0) return ResponseEntity.status(201).body("Producto agregado al catálogo correctamente");
        if (res == 1) return ResponseEntity.status(404).body("Catálogo no encontrado");
        if (res == 2) return ResponseEntity.status(404).body("Categoría no encontrada");
        if (res == 3) return ResponseEntity.status(409).body("El producto ya existe en este catálogo");
        if (res == 4) return ResponseEntity.status(400).body("Error: El ID de producto de inventario no existe en el inventario asignado a este catálogo");
        if (res == 5) return ResponseEntity.status(503).body("No se pudo verificar el producto porque el servicio de Inventario está fuera de línea");  

        return ResponseEntity.internalServerError().build();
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
        int res = productoCatalogoService.actualizarProducto(idCatalogo, idProductoCatalogo, productoActualizado);

        if (res == 0) return ResponseEntity.status(200).body("Producto actualizado correctamente");
        if (res == 1) return ResponseEntity.status(404).body("Producto no encontrado en el catálogo indicado");

        return ResponseEntity.internalServerError().build();
    }

    // Publicar u ocultar producto
    @PutMapping("/{idProductoCatalogo}/visibilidad")
    public ResponseEntity<String> cambiarVisibilidad(@PathVariable Long idCatalogo, @PathVariable Long idProductoCatalogo, @RequestParam boolean visible) {
        int res = productoCatalogoService.cambiarVisibilidad(idCatalogo, idProductoCatalogo, visible);

        if (res == 0) return ResponseEntity.status(200).body("Producto publicado correctamente");
        if (res == 1) return ResponseEntity.status(200).body("Producto ocultado correctamente");
        if (res == 2) return ResponseEntity.status(404).body("Producto no encontrado en el catálogo indicado");

        return ResponseEntity.internalServerError().build();
    }

    // Elimina producto del catálogo
    @DeleteMapping("/{idProductoCatalogo}")
    public ResponseEntity<String> eliminarProducto(@PathVariable Long idCatalogo, @PathVariable Long idProductoCatalogo) {
        int res = productoCatalogoService.eliminarProducto(idCatalogo, idProductoCatalogo);

        if (res == 0) return ResponseEntity.status(200).body("Producto eliminado del catálogo correctamente");
        if (res == 1) return ResponseEntity.status(404).body("Producto no encontrado en el catálogo indicado");

        return ResponseEntity.internalServerError().build();
    }

    // Consulta detalle del producto con datos obtenidos desde Inventario
    @GetMapping("/{idProductoCatalogo}/detalle")
    public ResponseEntity<?> obtenerDetalleProducto(@PathVariable Long idCatalogo, @PathVariable Long idProductoCatalogo) {
        try {
            DetalleProductoDTO detalle = productoCatalogoService.obtenerDetalleProducto(idCatalogo, idProductoCatalogo);
            return ResponseEntity.status(200).body(detalle);
            
        } catch (IllegalArgumentException error) {
            return ResponseEntity.status(404).body(error.getMessage());
            
        } catch (IllegalStateException error) {
            return ResponseEntity.status(502).body(error.getMessage());
            
        } catch (HttpClientErrorException.NotFound error) {
            return ResponseEntity.status(404).body("El producto relacionado no existe en el inventario de la tienda");
            
        } catch (RestClientException error) {
            error.printStackTrace();
            return ResponseEntity.status(503).body("No fue posible comunicarse con el servicio de inventario");
        }
    }
}