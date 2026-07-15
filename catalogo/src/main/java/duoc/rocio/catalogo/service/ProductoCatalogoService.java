package duoc.rocio.catalogo.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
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

    // Obtiene todos los productos de un catálogo (para la administracion)
    public List<ProductoCatalogo> obtenerProductosPorCatalogo(Long idCatalogo) {
        return productoCatalogoRepository.findByCatalogo_IdCatalogo(idCatalogo);
    }

    // Obtener solamente productos visibles (para los clientes)
    public List<ProductoCatalogo> obtenerProductosVisibles(Long idCatalogo) {
        return productoCatalogoRepository.findByCatalogo_IdCatalogoAndVisibleTrue(idCatalogo);
    }

    // Obtiene un producto específico dentro de un catálogo
    public Optional<ProductoCatalogo> obtenerProductoPorId(Long idCatalogo, Long idProductoCatalogo) {
        return productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(idProductoCatalogo, idCatalogo);
    }

    // Agrega un producto a un catálogo y le asigna una categoría
    public int agregarProducto(Long idCatalogo, Long idCategoria, ProductoCatalogo productoNuevo) {
        
        Optional<Catalogo> catalogoEncontrado = catalogoRepository.findById(idCatalogo);
        if (catalogoEncontrado.isEmpty()) {
            return 1;
        }

        Optional<Categoria> categoriaEncontrada = categoriaRepository.findById(idCategoria);
        if (categoriaEncontrada.isEmpty()) {
            return 2;
        }

        if (productoCatalogoRepository.existsByCatalogo_IdCatalogoAndIdProductoInventario(idCatalogo, productoNuevo.getIdProductoInventario())) {
            return 3;
        }

        try {
            Catalogo catalogo = catalogoEncontrado.get();
            String urlCheckStock = "http://localhost:8081/api/ecomarket/v1/productos/inventario/" + catalogo.getIdInventario() + "/producto/" + productoNuevo.getIdProductoInventario();
            
            restTemplate.getForEntity(urlCheckStock, Object.class);
            
        } catch (HttpClientErrorException.NotFound e) {
            return 4; 
        } catch (RestClientException e) {
            return 5; 
        }

        productoNuevo.setCatalogo(catalogoEncontrado.get());
        productoNuevo.setCategoria(categoriaEncontrada.get());
        productoCatalogoRepository.save(productoNuevo);

        return 0;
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
    public int actualizarProducto(Long idCatalogo, Long idProductoCatalogo, ProductoCatalogo productoActualizado) {

        Optional<ProductoCatalogo> productoEncontrado = productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(idProductoCatalogo, idCatalogo);
        if (productoEncontrado.isEmpty()) {
            return 1;
        }

        ProductoCatalogo producto = productoEncontrado.get();
        producto.setNombre(productoActualizado.getNombre());
        producto.setDescripcion(productoActualizado.getDescripcion());
        producto.setPrecio(productoActualizado.getPrecio());
        producto.setImagenUrl(productoActualizado.getImagenUrl());
        producto.setVisible(productoActualizado.isVisible());

        productoCatalogoRepository.save(producto);

        return 0;
    }

    // Cambiar la visibilidad de un producto
    public int cambiarVisibilidad(Long idCatalogo, Long idProductoCatalogo, boolean visible) {

        Optional<ProductoCatalogo> productoEncontrado = productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(idProductoCatalogo, idCatalogo);
        if (productoEncontrado.isEmpty()) {
            return 2;
        }

        ProductoCatalogo producto = productoEncontrado.get();
        producto.setVisible(visible);
        productoCatalogoRepository.save(producto);

        return visible ? 0 : 1;
    }

    // Eliminar producto del catálogo
    public int eliminarProducto(Long idCatalogo, Long idProductoCatalogo) {

        Optional<ProductoCatalogo> productoEncontrado = productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(idProductoCatalogo, idCatalogo);
        if (productoEncontrado.isEmpty()) {
            return 1;
        }

        productoCatalogoRepository.delete(productoEncontrado.get());
        return 0;
    }

    // Obtiene el detalle real del producto solicitado desde el microservicio de inventario
    public DetalleProductoDTO obtenerDetalleProducto(Long idCatalogo, Long idProductoCatalogo) throws RestClientException {

        Optional<ProductoCatalogo> productoEncontrado = productoCatalogoRepository.findByIdProductoCatalogoAndCatalogo_IdCatalogo(idProductoCatalogo, idCatalogo);
        if (productoEncontrado.isEmpty()) {
            throw new IllegalArgumentException("Producto no encontrado en el catálogo indicado");
        }

        ProductoCatalogo producto = productoEncontrado.get();
        Catalogo catalogo = producto.getCatalogo();
        String urlInventario = "http://localhost:8081/api/ecomarket/v1/productos/inventario/" + catalogo.getIdInventario() + "/producto/" + producto.getIdProductoInventario();

        InventarioProductoDTO inventarioProducto = restTemplate.getForEntity(urlInventario, InventarioProductoDTO.class).getBody();
        
        if (inventarioProducto == null) {
            throw new IllegalStateException("Inventario no entregó información del producto");
        }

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

        detalle.setDisponible(producto.isVisible() && inventarioProducto.getStockActual() > 0);
    
        return detalle;
    }
}