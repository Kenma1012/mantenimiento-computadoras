package com.epiis.mantenimiento_computadoras.dto.request;

public class DetalleSolicitudRequestDTO {

    private Long idSolicitud;
    private Long idServicio;
    private Integer cantidad;

    public DetalleSolicitudRequestDTO() {
    }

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
