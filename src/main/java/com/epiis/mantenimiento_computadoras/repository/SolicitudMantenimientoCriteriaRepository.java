package com.epiis.mantenimiento_computadoras.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.epiis.mantenimiento_computadoras.entity.SolicitudMantenimiento;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@Repository
public class SolicitudMantenimientoCriteriaRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public List<SolicitudMantenimiento> buscar(
            String estado,
            String prioridad,
            Long idTecnico,
            String titulo) {

        // Constructor de consultas Criteria
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        // Definimos la entidad que vamos a consultar
        CriteriaQuery<SolicitudMantenimiento> query =
                cb.createQuery(SolicitudMantenimiento.class);

        Root<SolicitudMantenimiento> root =
                query.from(SolicitudMantenimiento.class);

        // Lista de condiciones o predicados
        List<Predicate> predicados = new ArrayList<>();

        // Filtro por estado
        if (estado != null && !estado.isBlank()) {
            predicados.add(
                cb.equal(root.get("estado"), estado)
            );
        }

        // Filtro por prioridad
        if (prioridad != null && !prioridad.isBlank()) {
            predicados.add(
                cb.equal(root.get("prioridad"), prioridad)
            );
        }

        // Filtro por técnico asignado
        if (idTecnico != null) {
            predicados.add(
                cb.equal(
                    root.get("tecnico").get("idTecnico"),
                    idTecnico
                )
            );
        }

        // Filtro por título
        if (titulo != null && !titulo.isBlank()) {
            predicados.add(
                cb.like(
                    cb.lower(root.get("titulo")),
                    "%" + titulo.toLowerCase().trim() + "%"
                )
            );
        }

        // Combinamos todos los predicados
        query.where(
            cb.and(predicados.toArray(new Predicate[0]))
        );

        // Ejecutamos la consulta
        TypedQuery<SolicitudMantenimiento> consulta =
                entityManager.createQuery(query);

        return consulta.getResultList();
    }
}
