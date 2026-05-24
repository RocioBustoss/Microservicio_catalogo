package duoc.rocio.catalogo.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import duoc.rocio.catalogo.model.Catalogo;
import duoc.rocio.catalogo.model.Categoria;
import duoc.rocio.catalogo.model.ProductoCatalogo;
import duoc.rocio.catalogo.repository.CatalogoRepository;
import duoc.rocio.catalogo.repository.CategoriaRepository;
import duoc.rocio.catalogo.repository.ProductoCatalogoRepository;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import duoc.rocio.catalogo.dto.DetalleProductoDTO;
import duoc.rocio.catalogo.dto.InventarioProductoDTO;

@Service
public class ProductoCatalogoService {

    @Autowired
    private ProductoCatalogoRepository productoCatalogoRepository;

    @Autowired
    private CatalogoRepository catalogoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private RestTemplate restTemplate;


    // Obtener todos los productos de un catálogo (para la administracion)
    public List<ProductoCatalogo> obtenerProductosPorCatalogo(Long idCatalogo) {
        return productoCatalogoRepository.findByCatalogo_IdCatalogo(idCatalogo);
    }


    // Obtener solamente productos visibles (para los clientes)
    public List<ProductoCatalogo> obtenerProductosVisibles(Long idCatalogo) {
        return productoCatalogoRepository.findByCatalogo_IdCatalogoAndVisibleTrue(idCatalogo);
    }


    // Obtiene un producto específico dentro de un catálogo
    public ResponseEntity<?> obtenerProductoPorId(Long idCatalogo, Long idProductoCatalogo) {

        //Busca un producto segpun su id de productoCatalogo e id de catálogo
        Optional<ProductoCatalogo> producto = productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(idProductoCatalogo, idCatalogo);

        // Si no encuentra un objeto, arroja estado 404 (no encontrado)
        if (producto.isEmpty()) {
            return ResponseEntity.status(404).body("Producto no encontrado en el catálogo indicado");
        }

        // Si encuentra un objeto, lo devuelve.
        return ResponseEntity.status(200).body(producto.get());
    }


    //Agrega un producto a un catálogo y le asigna una categoría
    public ResponseEntity<String> agregarProducto(Long idCatalogo, Long idCategoria, ProductoCatalogo productoNuevo) {
    
        //Busca el catálogo por id
        Optional<Catalogo> catalogoEncontrado = catalogoRepository.findById(idCatalogo);

        //Si no encuentra un catálogo arroja estado 404 (no encontrado)
        if (catalogoEncontrado.isEmpty()) {
            return ResponseEntity.status(404).body("Catálogo no encontrado");
        }

        //Busca la categoría por id
        Optional<Categoria> categoriaEncontrada = categoriaRepository.findById(idCategoria);

        //Si no encuentra una categoría arroja estado 404 (no encontrado)
        if (categoriaEncontrada.isEmpty()) {
            return ResponseEntity.status(404).body("Categoría no encontrada");
        }

        //Verifica que el producto a agregar no exista en el catálogo
        if (productoCatalogoRepository.existsByCatalogo_IdCatalogoAndIdProductoInventario(idCatalogo, productoNuevo.getIdProductoInventario())) {

            return ResponseEntity.status(409).body("El producto ya existe en este catálogo");
        }

        //Si no existe el producto en el catálogo, asigna catalogo y categoría
        productoNuevo.setCatalogo(catalogoEncontrado.get());
        productoNuevo.setCategoria(categoriaEncontrada.get());

        productoCatalogoRepository.save(productoNuevo);

        return ResponseEntity.status(201).body("Producto agregado al catálogo correctamente");
    }


    // Buscar productos visibles por nombre
    public List<ProductoCatalogo> buscarPorNombre(Long idCatalogo, String nombre) {
        return productoCatalogoRepository.findByCatalogo_IdCatalogoAndNombreContainingIgnoreCaseAndVisibleTrue(idCatalogo, nombre);
    }


    // Filtrar productos visibles por categoría
    public List<ProductoCatalogo> filtrarPorCategoria(Long idCatalogo, Long idCategoria) {
        return productoCatalogoRepository.findByCatalogo_IdCatalogoAndCategoria_IdCategoriaAndVisibleTrue(idCatalogo, idCategoria);
    }


    // Filtrar productos visibles por rango de precio
    public List<ProductoCatalogo> filtrarPorPrecio(Long idCatalogo, BigDecimal precioMinimo, BigDecimal precioMaximo) {
        return productoCatalogoRepository.findByCatalogo_IdCatalogoAndPrecioBetweenAndVisibleTrue(idCatalogo, precioMinimo, precioMaximo);
    }


    // Actualizar datos de un producto
    public ResponseEntity<String> actualizarProducto(Long idCatalogo, Long idProductoCatalogo, ProductoCatalogo productoActualizado) {

        // Busca el producto en la base de datos de catálogo según id de ProductoCatalogo e id de catálogo
        Optional<ProductoCatalogo> productoEncontrado = productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(idProductoCatalogo, idCatalogo);

        // si no encuentra un producto en el catálogo, arroja estado 404
        if (productoEncontrado.isEmpty()) {
            return ResponseEntity.status(404).body("Producto no encontrado en el catálogo indicado");
        }

        // Si encuentra un producto, actualiza los datos del producto existente con los datos que llegan desde postman
        ProductoCatalogo producto = productoEncontrado.get();

        producto.setNombre(productoActualizado.getNombre());
        producto.setDescripcion(productoActualizado.getDescripcion());
        producto.setPrecio(productoActualizado.getPrecio());
        producto.setImagenUrl(productoActualizado.getImagenUrl());
        producto.setVisible(productoActualizado.isVisible());

        productoCatalogoRepository.save(producto);

        return ResponseEntity.status(200).body("Producto actualizado correctamente");
    }


    // Cambiar la visibilidad de un producto
    public ResponseEntity<String> cambiarVisibilidad(Long idCatalogo, Long idProductoCatalogo, boolean visible) {

        // Busca el producto en un catálogo específico
        Optional<ProductoCatalogo> productoEncontrado = productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(idProductoCatalogo, idCatalogo);

        // Si no encuentra un producto, arroja estado 404 (no encontrado)
        if (productoEncontrado.isEmpty()) {
            return ResponseEntity.status(404).body("Producto no encontrado en el catálogo indicado");
        }

        // Si encuentra un producto en el catálogo, cambia su visibilidad acorde al booleano entregado
        ProductoCatalogo producto = productoEncontrado.get();
        producto.setVisible(visible);

        productoCatalogoRepository.save(producto);

        if (visible) {
            return ResponseEntity.status(200).body("Producto publicado correctamente");
        }

        return ResponseEntity.status(200).body("Producto ocultado correctamente");
    }


    // Eliminar producto del catálogo
    public ResponseEntity<String> eliminarProducto(Long idCatalogo, Long idProductoCatalogo) {

        //Busca el producto a eliminar
        Optional<ProductoCatalogo> productoEncontrado = productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(idProductoCatalogo, idCatalogo);

        // Si no lo encuentra, arroja estado 404 (no encontrado)
        if (productoEncontrado.isEmpty()) {
            return ResponseEntity.status(404).body("Producto no encontrado en el catálogo indicado");
        }

        // Si lo encuentra, lo elimina
        productoCatalogoRepository.delete(productoEncontrado.get());

        return ResponseEntity.status(200).body("Producto eliminado del catálogo correctamente");
    }


    // Obtiene el detalle real del producto solicitado desde el microservicio de inventario
    public ResponseEntity<?> obtenerDetalleProducto(Long idCatalogo, Long idProductoCatalogo) {

        // Busca el producto en base a su id de catálogo e id de ProductoCatalogo
        Optional<ProductoCatalogo> productoEncontrado =productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(idProductoCatalogo, idCatalogo);

        //Si no encuentra un producto, arroja estado 404 (no encontrado)
        if (productoEncontrado.isEmpty()) {
            return ResponseEntity.status(404).body("Producto no encontrado en el catálogo indicado");
        }

        // Si encuentra un producto, obtiene el objeto y lo guarda en la variable producto. Desde producto obtiene su catalogo 
        ProductoCatalogo producto = productoEncontrado.get();
        Catalogo catalogo = producto.getCatalogo();

        //Construye la url de la api de inventario
        String urlInventario =
                "http://localhost:8081/api/ecomarket/v1/productos/inventario/" + catalogo.getIdInventario() + "/producto/" + producto.getIdProductoInventario() + "/stock";

        try {

            //Hace la solicitud a la base de datos mediante la api de inventario, almacenando el objeto Inventario en el DTO
            ResponseEntity<InventarioProductoDTO> respuestaInventario = restTemplate.getForEntity(urlInventario, InventarioProductoDTO.class);
            InventarioProductoDTO inventarioProducto = respuestaInventario.getBody();
            
            //Si no llegó nada, arroja estado 502 (bad gateway)
            if (inventarioProducto == null) {
                return ResponseEntity.status(502).body("Inventario no entregó información del producto");
            }

            // Si llegó un objeto al DTO, traspasa la información del producto al DetalleProducto
            DetalleProductoDTO detalle = new DetalleProductoDTO();

            detalle.setIdProductoCatalogo(producto.getIdProductoCatalogo());
            detalle.setIdProductoInventario(producto.getIdProductoInventario());
            detalle.setNombre(producto.getNombre());
            detalle.setDescripcion(producto.getDescripcion());
            detalle.setPrecio(producto.getPrecio());
            detalle.setImagenUrl(producto.getImagenUrl());
            detalle.setCategoria(producto.getCategoria().getNombre());
            detalle.setVisible(producto.isVisible());

            detalle.setStockDisponible(inventarioProducto.getStockActual());
            detalle.setEstadoStock(inventarioProducto.getEstadoProd());
            detalle.setDisponible(producto.isVisible() && inventarioProducto.getStockActual() > 0
            );

            return ResponseEntity.status(200).body(detalle);

        } catch (HttpClientErrorException.NotFound error) {
            return ResponseEntity.status(404).body("El producto relacionado no existe en el inventario de la tienda");

        } catch (RestClientException error) {
            return ResponseEntity.status(503).body("No fue posible comunicarse con el servicio de inventario");
        }
    }
}