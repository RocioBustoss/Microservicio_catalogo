package duoc.rocio.catalogo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class InventarioProductoDTO {

    private Long idProducto;

    @JsonProperty("nombreProd") 
    private String nombreProInv;

    private String codigoSku;
    private String fechaCaducidad; 
    private Integer stockActual; 

    private String estadoProd;
}