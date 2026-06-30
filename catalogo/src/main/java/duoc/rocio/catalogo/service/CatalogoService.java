package duoc.rocio.catalogo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import duoc.rocio.catalogo.model.Catalogo;
import duoc.rocio.catalogo.repository.CatalogoRepository;

@Service
public class CatalogoService {

    @Autowired
    private CatalogoRepository catalogoRepository;

    // Obtiene todos los catalogos disponibles en la base de datos
    public List<Catalogo> obtenerCatalogos() {
        return catalogoRepository.findAll();
    }

    // Obtiene un catálogo por su id
    public Optional<Catalogo> obtenerCatalogoPorId(Long idCatalogo) {
        return catalogoRepository.findById(idCatalogo);
    }

    // Obtiene el catálogo que pertenece a una tienda
    public Optional<Catalogo> obtenerCatalogoPorTienda(Long idTienda) {
        return catalogoRepository.findByIdTienda(idTienda);
    }

    // Obtiene el catálogo asociado a un inventario
    public Optional<Catalogo> obtenerCatalogoPorInventario(Long idInventario) {
        return catalogoRepository.findByIdInventario(idInventario);
    }

    // Busca el catálogo por nombre
    public List<Catalogo> buscarPorNombre(String nombre) {
        return catalogoRepository.findByNombreContainingIgnoreCase(nombre);
    }

    // Busca catálogos por estado activo/inactivo
    public List<Catalogo> buscarPorEstado(boolean activo) {
        return catalogoRepository.findByActivo(activo);
    }

    // Crea un catálogo para una tienda
    public int guardarCatalogo(Catalogo catalogoNuevo) {
        if (catalogoRepository.existsByIdTienda(catalogoNuevo.getIdTienda())) return 1;
        if (catalogoRepository.existsByIdInventario(catalogoNuevo.getIdInventario())) return 2;

        catalogoRepository.save(catalogoNuevo);
        return 0;
    }

    // Actualizar catálogo
    public int actualizarCatalogo(Long idCatalogo, Catalogo catalogoActualizado) {
        Optional<Catalogo> catalogoOpt = catalogoRepository.findById(idCatalogo);
        if (catalogoOpt.isEmpty()) return 1;

        Catalogo catalogo = catalogoOpt.get();
        catalogo.setNombre(catalogoActualizado.getNombre());
        catalogo.setDescripcion(catalogoActualizado.getDescripcion());
        catalogo.setActivo(catalogoActualizado.isActivo());

        catalogoRepository.save(catalogo);
        return 0;
    }

    // Activar o desactivar catálogo
    public int cambiarEstadoCatalogo(Long idCatalogo, boolean activo) {
        Optional<Catalogo> catalogoOpt = catalogoRepository.findById(idCatalogo);
        if (catalogoOpt.isEmpty()) return 1;

        Catalogo catalogo = catalogoOpt.get();
        catalogo.setActivo(activo);
        catalogoRepository.save(catalogo);
        return 0;
    }

    // Eliminar catálogo
    public int eliminarCatalogo(Long idCatalogo) {
        if (!catalogoRepository.existsById(idCatalogo)) return 1;

        catalogoRepository.deleteById(idCatalogo);
        return 0;
    }
}