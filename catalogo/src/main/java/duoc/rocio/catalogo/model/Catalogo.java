package duoc.rocio.catalogo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "catalogo", 
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_catalogo_tienda", columnNames = {"id_tienda"}),
        @UniqueConstraint(name = "uk_catalogo_inventario", columnNames = {"id_inventario"})
    }
)
public class Catalogo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCatalogo;

    @NotNull
    @Column(name = "id_tienda", nullable = false)
    private Long idTienda;

    @NotNull
    @Column(name = "id_inventario", nullable = false)
    private Long idInventario;

    @NotBlank
    @Column(name = "nombre_catalogo", nullable = false)
    private String nombre;

    @NotBlank
    @Column(name = "descripcion_catalogo", nullable = false)
    private String descripcion;

    @Column(name = "catalogo_activo", nullable = false)
    private boolean activo;
}