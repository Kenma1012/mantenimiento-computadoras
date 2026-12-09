package com.epiis.mantenimiento_computadoras.repository;

import com.epiis.mantenimiento_computadoras.entity.DetalleComprobante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetalleComprobanteRepository
        extends JpaRepository<DetalleComprobante, Long> {

    List<DetalleComprobante> findByComprobante_IdComprobante(
            Long idComprobante
    );

    List<DetalleComprobante> findByDetalleSolicitud_IdDetalleSolicitud(
            Long idDetalleSolicitud
    );
}
