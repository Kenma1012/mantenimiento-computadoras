package com.epiis.mantenimiento_computadoras.dto.request;
import jakarta.validation.constraints.*;

public class ComprobanteRequestDTO {

	@NotBlank(message = "Debe indicar el tipo de comprobante")
	@Pattern(regexp = "(?i)BOLETA|FACTURA",
	         message = "El tipo debe ser BOLETA o FACTURA")
	private String tipoComprobante;
	 public String getTipoComprobante() {
	        return tipoComprobante;
	    }
    public void setTipoComprobante(String tipoComprobante) {
        this.tipoComprobante = tipoComprobante;
    }
}
