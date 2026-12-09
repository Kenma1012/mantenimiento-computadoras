
package com.epiis.mantenimiento_computadoras.repository;

import com.epiis.mantenimiento_computadoras.entity.CategoriaEquipo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoriaEquipoRepository extends JpaRepository<CategoriaEquipo, Long> {

    Optional<CategoriaEquipo> findByNombre(String nombre);

}
