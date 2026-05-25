package duoc.rocio.catalogo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import duoc.rocio.catalogo.model.Categoria;
import duoc.rocio.catalogo.repository.CategoriaRepository;

@Service
public class CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;

    //Obtiene todas las categorías
    public List<Categoria> obtenerCategorias() {
        return categoriaRepository.findAll();
    }

    //Busca una categoría por id
    public Optional<Categoria> obtenerCategoriaPorId(Long idCategoria) {
        return categoriaRepository.findById(idCategoria);
    }

    // Buscar categorías por nombre
    public List<Categoria> buscarPorNombre(String nombreBuscado) {
        return categoriaRepository.findByNombreContainingIgnoreCase(nombreBuscado);
    }

    // Crea una nueva categoría
    public ResponseEntity<String> guardarCategoria(Categoria categoriaNueva) {

        //Busca la categoría por nombre, si es que ya existe arroja estado 409 (conflicto)
        if (categoriaRepository.existsByNombreIgnoreCase(categoriaNueva.getNombre())) {
            return ResponseEntity.status(409).body("La categoría ya existe");
        }

        categoriaRepository.save(categoriaNueva);

        return ResponseEntity.status(201).body("Categoría registrada correctamente");
    }

    // Actualizar categoría
    public ResponseEntity<String> actualizarCategoria(Long idCategoria, Categoria categoriaActualizada) {

        // Busca la categoría por id
        Optional<Categoria> categoriaEncontrada = categoriaRepository.findById(idCategoria);

        //Si no encuentra categorías, no puede actualizar y arroja estado 404 (no encontrado)
        if (categoriaEncontrada.isEmpty()) {
            return ResponseEntity.status(404).body("Categoría no encontrada");
        }

        //Si es que encuentra una categoría, guarda el objeto en la variable categoria
        Categoria categoria = categoriaEncontrada.get();

        //Si el nombre de la categoría a actualizar es igual al nombre de la categoría que llega de postman, Y en la base de datos ya existe una categoría con ese nombre
        //devuelve estado 409 (conflicto)
        if (!categoria.getNombre().equalsIgnoreCase(categoriaActualizada.getNombre()) && categoriaRepository.existsByNombreIgnoreCase(categoriaActualizada.getNombre())) {
            return ResponseEntity.status(409).body("Ya existe otra categoría con ese nombre");
        }

        // Actualiza los valores del objeto categoría con la categoría actualizada y guarda el objeto
        categoria.setNombre(categoriaActualizada.getNombre());
        categoria.setDescripcion(categoriaActualizada.getDescripcion());

        categoriaRepository.save(categoria);

        return ResponseEntity.status(200).body("Categoría actualizada correctamente");
    }

    // Eliminar categoría
    public ResponseEntity<String> eliminarCategoria(Long idCategoria) {

        if (!categoriaRepository.existsById(idCategoria)) {
            return ResponseEntity.status(404).body("Categoría no encontrada");
        }

        categoriaRepository.deleteById(idCategoria);

        return ResponseEntity.status(200).body("Categoría eliminada correctamente");
    }
}