package com.epiis.mantenimiento_computadoras.dto.request;

public class ComprobanteRequestDTO {

    private String tipoComprobante;

    public ComprobanteRequestDTO() {
    }

    public String getTipoComprobante() {
        return tipoComprobante;
    }

    public void setTipoComprobante(String tipoComprobante) {
        this.tipoComprobante = tipoComprobante;
    }
}
