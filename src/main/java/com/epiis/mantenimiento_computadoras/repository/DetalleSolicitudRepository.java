package com.epiis.mantenimiento_computadoras.repository;

import com.epiis.mantenimiento_computadoras.entity.DetalleSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetalleSolicitudRepository
        extends JpaRepository<DetalleSolicitud, Long> {

    List<DetalleSolicitud> findBySolicitud_IdSolicitud(Long idSolicitud);

    List<DetalleSolicitud> findByServicio_IdServicio(Long idServicio);
}
