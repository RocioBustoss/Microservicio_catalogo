package duoc.rocio.catalogo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import duoc.rocio.catalogo.model.Categoria;
import duoc.rocio.catalogo.repository.CategoriaRepository;

@Service
public class CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;

    // Obtiene todas las categorías
    public List<Categoria> obtenerCategorias() {
        return categoriaRepository.findAll();
    }

    // Busca una categoría por id
    public Optional<Categoria> obtenerCategoriaPorId(Long idCategoria) {
        return categoriaRepository.findById(idCategoria);
    }

    // Buscar categorías por nombre
    public List<Categoria> buscarPorNombre(String nombreBuscado) {
        return categoriaRepository.findByNombreContainingIgnoreCase(nombreBuscado);
    }

    // Crea una nueva categoría
    public int guardarCategoria(Categoria categoriaNueva) {
        if (categoriaRepository.existsByNombreIgnoreCase(categoriaNueva.getNombre())) {
            return 1;
        }

        categoriaRepository.save(categoriaNueva);
        return 0;
    }

    // Actualizar categoría
    public int actualizarCategoria(Long idCategoria, Categoria categoriaActualizada) {
        Optional<Categoria> categoriaOpt = categoriaRepository.findById(idCategoria);
        
        if (categoriaOpt.isEmpty()) {
            return 1;
        }

        Categoria categoria = categoriaOpt.get();

        if (!categoria.getNombre().equalsIgnoreCase(categoriaActualizada.getNombre()) 
            && categoriaRepository.existsByNombreIgnoreCase(categoriaActualizada.getNombre())) {
            return 2;
        }

        categoria.setNombre(categoriaActualizada.getNombre());
        categoria.setDescripcion(categoriaActualizada.getDescripcion());
        categoriaRepository.save(categoria);

        return 0;
    }

    // Eliminar categoría
    public int eliminarCategoria(Long idCategoria) {
        if (!categoriaRepository.existsById(idCategoria)) {
            return 1;
        }

        categoriaRepository.deleteById(idCategoria);
        return 0;
    }
}