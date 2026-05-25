package duoc.rocio.catalogo.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class InventarioProductoDTO {

    private Long idProducto;
    private String nombreProInv;
    private String codigoSku;
    private LocalDate fechaCaducidad;
    private int stockActual;
    private int stockMinimo;
    private String estadoProd;
}