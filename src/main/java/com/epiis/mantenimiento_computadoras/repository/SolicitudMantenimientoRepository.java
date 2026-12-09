
package com.epiis.mantenimiento_computadoras.repository;

import com.epiis.mantenimiento_computadoras.entity.SolicitudMantenimiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SolicitudMantenimientoRepository extends JpaRepository<SolicitudMantenimiento, Long> {

    List<SolicitudMantenimiento> findByEstado(String estado);

    List<SolicitudMantenimiento> findByTecnicoIdTecnico(Long idTecnico);

    List<SolicitudMantenimiento> findByTecnicoIdTecnicoOrderByFechaAsignacionDesc(Long idTecnico);

    List<SolicitudMantenimiento> findByEquipo_Cliente_IdClienteOrderByIdSolicitudDesc(Long idCliente);

}
