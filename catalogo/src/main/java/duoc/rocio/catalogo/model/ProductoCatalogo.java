package duoc.rocio.catalogo.model;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "producto_catalogo",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_catalogo_producto_inventario", columnNames = {"id_catalogo", "id_producto_inventario"})
    }
)
public class ProductoCatalogo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProductoCatalogo;

    // Id del producto viene desde el microservicio de inventario
    @NotNull
    @Column(name = "id_producto_inventario", nullable = false)
    private Long idProductoInventario;

    @NotBlank
    @Column(name = "nombre_producto", nullable = false)
    private String nombre;

    @NotBlank
    @Column(name = "descripcion_producto", nullable = false)
    private String descripcion;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    @Column(name = "precio_producto", nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @NotBlank
    @Column(name = "imagen_url", nullable = false)
    private String imagenUrl;

    @Column(name = "producto_visible", nullable = false)
    private boolean visible;

    //Muchos productos pueden pertenecer al mismo catalogo
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_catalogo", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Catalogo catalogo;

    //Muchos productos pueden pertenecer a la misma categoria
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Categoria categoria;
}