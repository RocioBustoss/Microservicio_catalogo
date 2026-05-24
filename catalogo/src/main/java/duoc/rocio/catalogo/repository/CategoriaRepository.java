package duoc.rocio.catalogo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import duoc.rocio.catalogo.model.Categoria;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    //Busca categorías por nombre
    List<Categoria> findByNombreContainingIgnoreCase(String nombre);

    //Verifica que exista la categoría por su nombre
    boolean existsByNombreIgnoreCase(String nombre);
}