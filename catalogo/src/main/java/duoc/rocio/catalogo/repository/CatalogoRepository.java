package duoc.rocio.catalogo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import duoc.rocio.catalogo.model.Catalogo;

@Repository
public interface CatalogoRepository extends JpaRepository<Catalogo, Long> {

    //Encontrar el catalogo por su tienda
    Optional<Catalogo> findByIdTienda(Long idTienda);

    //Encontrar el catálogo por su id de inventario
    Optional<Catalogo> findByIdInventario(Long idInventario);

    //Encontrar un catálogo por nombre
    List<Catalogo> findByNombreContainingIgnoreCase(String nombre);

    //Encontrar los catálogos activos
    List<Catalogo> findByActivo(boolean activo);

    //Verifica que el catálogo exista por id de tienda
    boolean existsByIdTienda(Long idTienda);

    //Verifica que el catálogo exista por id de inventario
    boolean existsByIdInventario(Long idInventario);
}