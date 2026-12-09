package com.epiis.mantenimiento_computadoras.repository;

import com.epiis.mantenimiento_computadoras.entity.RegistroMantenimiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RegistroMantenimientoRepository extends JpaRepository<RegistroMantenimiento, Long> {

    List<RegistroMantenimiento> findBySolicitudIdSolicitud(Long idSolicitud);

    List<RegistroMantenimiento> findByTecnicoIdTecnico(Long idTecnico);

    Optional<RegistroMantenimiento> findFirstBySolicitud_IdSolicitudOrderByIdRegistroDesc(Long idSolicitud);

}
