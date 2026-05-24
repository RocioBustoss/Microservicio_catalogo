package duoc.rocio.catalogo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import duoc.rocio.catalogo.model.Catalogo;
import duoc.rocio.catalogo.repository.CatalogoRepository;

@Service
public class CatalogoService {

    @Autowired
    private CatalogoRepository catalogoRepository;

    //Obtiene todos los catalogos disponibles en la base de datos
    public List<Catalogo> obtenerCatalogos() {
        return catalogoRepository.findAll();
    }

    //Obtiene un catálogo por su id
    public Optional<Catalogo> obtenerCatalogoPorId(Long idCatalogo) {
        return catalogoRepository.findById(idCatalogo);
    }

    //Obtiene el catálogo que pertenece a una tienda
    public Optional<Catalogo> obtenerCatalogoPorTienda(Long idTienda) {
        return catalogoRepository.findByIdTienda(idTienda);
    }

    //Obtiene el catálogo asociado a un inventario
    public Optional<Catalogo> obtenerCatalogoPorInventario(Long idInventario) {
        return catalogoRepository.findByIdInventario(idInventario);
    }

    //Busca el catálogo por nombre
    public List<Catalogo> buscarPorNombre(String nombre) {
        return catalogoRepository.findByNombreContainingIgnoreCase(nombre);
    }

    //Busca catálogos por estado activo/inactivo
    public List<Catalogo> buscarPorEstado(boolean activo) {
        return catalogoRepository.findByActivo(activo);
    }

    //Crea un catálogo para una tienda
    public ResponseEntity<String> guardarCatalogo(Catalogo catalogoNuevo) {

        //Si la tienda ya tiene un catálogo, arroja estado 409 (conflicto)
        if (catalogoRepository.existsByIdTienda(catalogoNuevo.getIdTienda())) {
            return ResponseEntity.status(409).body("La tienda ya tiene un catálogo registrado");
        }

        //Si el inventario ya tiene un catálogo asociado, arroja estado 409 (conflicto)
        if (catalogoRepository.existsByIdInventario(catalogoNuevo.getIdInventario())) {
            return ResponseEntity.status(409).body("El inventario ya se encuentra asociado a otro catálogo");
        }

        //si no hay errores, guarda el nuevo catálogo
        catalogoRepository.save(catalogoNuevo);
        return ResponseEntity.status(201).body("Catálogo registrado correctamente");
    }

    // Actualizar catálogo
    public ResponseEntity<String> actualizarCatalogo(Long idCatalogo, Catalogo catalogoActualizado) {

        //Busca el catálogo por su id
        Optional<Catalogo> catalogoEncontrado = catalogoRepository.findById(idCatalogo);

        //Si no encuentra algún catálogo con ese id, arroja estado 404 (no encontrado)
        if (catalogoEncontrado.isEmpty()) {
            return ResponseEntity.status(404).body("Catálogo no encontrado");
        }

        //Si encuentra un catálogo, guarda el objeto en la variable catalogo y le asigna los valores entregados en postman
        Catalogo catalogo = catalogoEncontrado.get();

        catalogo.setNombre(catalogoActualizado.getNombre());
        catalogo.setDescripcion(catalogoActualizado.getDescripcion());
        catalogo.setActivo(catalogoActualizado.isActivo());

        catalogoRepository.save(catalogo);

        return ResponseEntity.status(200).body("Catálogo actualizado correctamente");
    }

    // Activar o desactivar catálogo
    public ResponseEntity<String> cambiarEstadoCatalogo(Long idCatalogo, boolean activo) {

        //Busca el catálogo por su id
        Optional<Catalogo> catalogoEncontrado = catalogoRepository.findById(idCatalogo);

        //Si no encuentra algún catálogo con ese id, arroja estado 404 (no encontrado)
        if (catalogoEncontrado.isEmpty()) {
            return ResponseEntity.status(404).body("Catálogo no encontrado");
        }

        //Si encuentra un catálogo, guarda el objeto en la variable catalogo y le cambia el estado
        Catalogo catalogo = catalogoEncontrado.get();
        catalogo.setActivo(activo);

        catalogoRepository.save(catalogo);

        if (activo) {
            return ResponseEntity.status(200).body("Catálogo activado correctamente");
        }

        return ResponseEntity.status(200).body("Catálogo desactivado correctamente");
    }

    // Eliminar catálogo
    public ResponseEntity<String> eliminarCatalogo(Long idCatalogo) {

        //Busca el catálogo por id, y si no existe arroja estado 404 (no encontrado)
        if (!catalogoRepository.existsById(idCatalogo)) {
            return ResponseEntity.status(404).body("Catálogo no encontrado");
        }

        catalogoRepository.deleteById(idCatalogo);

        return ResponseEntity.status(200).body("Catálogo eliminado correctamente");
    }
}