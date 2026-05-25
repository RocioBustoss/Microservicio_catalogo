package duoc.rocio.catalogo.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import duoc.rocio.catalogo.model.ProductoCatalogo;

@Repository
public interface ProductoCatalogoRepository extends JpaRepository<ProductoCatalogo, Long> {

    //Muestra todos los productos de un catalogo
    List<ProductoCatalogo> findByCatalogo_IdCatalogo(Long idCatalogo);

    //Muestra solo los productos visibles
    List<ProductoCatalogo> findByCatalogo_IdCatalogoAndVisibleTrue(Long idCatalogo);

    //Busca un producto especifico dentro de un catalogo
    Optional<ProductoCatalogo> findByIdProductoCatalogoAndCatalogo_IdCatalogo(Long idProductoCatalogo, Long idCatalogo);

    //Buscar productos visibles por nombre
    List<ProductoCatalogo> findByCatalogo_IdCatalogoAndNombreContainingIgnoreCaseAndVisibleTrue(Long idCatalogo, String nombre);

    //filtra los productos visibles por categoría
    List<ProductoCatalogo> findByCatalogo_IdCatalogoAndCategoria_IdCategoriaAndVisibleTrue(Long idCatalogo, Long idCategoria);

    //Filtra los productos visibles en un rango de precio
    List<ProductoCatalogo> findByCatalogo_IdCatalogoAndPrecioBetweenAndVisibleTrue(Long idCatalogo, BigDecimal precioMinimo, BigDecimal precioMaximo);

    // Evitar repetir el mismo producto inventario en un catálogo
    boolean existsByCatalogo_IdCatalogoAndIdProductoInventario(Long idCatalogo, Long idProductoInventario);
}