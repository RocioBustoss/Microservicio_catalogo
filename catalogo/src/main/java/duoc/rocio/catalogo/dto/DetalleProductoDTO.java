package duoc.rocio.catalogo.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DetalleProductoDTO {

    private Long idProductoCatalogo;
    private Long idProductoInventario;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private String imagenUrl;
    private String categoria;
    private boolean visible;

    private int stockDisponible;
    private String estadoStock;
    private boolean disponible;
}