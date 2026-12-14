package com.epiis.mantenimiento_computadoras.dto.request;
import jakarta.validation.constraints.*;

public class DetalleSolicitudRequestDTO {

	@NotNull(message = "Debe indicar la solicitud")
	private Long idSolicitud;

	@NotNull(message = "Debe indicar el servicio")
	private Long idServicio;

	@NotNull(message = "Debe indicar la cantidad")
	@Min(value = 1, message = "La cantidad debe ser mayor que cero")
	private Integer cantidad;
	
    public Long getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(Long idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public Long getIdServicio() {
        return idServicio;
    }

    public void setIdServicio(Long idServicio) {
        this.idServicio = idServicio;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}
