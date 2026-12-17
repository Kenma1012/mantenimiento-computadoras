
package com.epiis.mantenimiento_computadoras.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.epiis.mantenimiento_computadoras.entity.SolicitudMantenimiento;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

class SolicitudMantenimientoCriteriaRepositoryTest {

    private EntityManager entityManager;
    private CriteriaBuilder cb;
    private CriteriaQuery<SolicitudMantenimiento> query;
    private Root<SolicitudMantenimiento> root;
    private TypedQuery<SolicitudMantenimiento> consulta;
    private SolicitudMantenimientoCriteriaRepository repository;

    @BeforeEach
    void setUp() {
        entityManager = mock(EntityManager.class);
        cb = mock(CriteriaBuilder.class);
        query = mock(CriteriaQuery.class);
        root = mock(Root.class);
        consulta = mock(TypedQuery.class);

        repository = new SolicitudMantenimientoCriteriaRepository();

        ReflectionTestUtils.setField(
                repository, "entityManager", entityManager
        );

        when(entityManager.getCriteriaBuilder()).thenReturn(cb);
        when(cb.createQuery(SolicitudMantenimiento.class))
                .thenReturn(query);
        when(query.from(SolicitudMantenimiento.class)).thenReturn(root);
        when(entityManager.createQuery(query)).thenReturn(consulta);
        when(consulta.getResultList()).thenReturn(List.of());
        Predicate predicado = mock(Predicate.class);
        when(cb.and(any(Predicate[].class)))
                .thenReturn(predicado);
        when(query.where(any(Predicate[].class))).thenReturn(query);
    }

    @Test
    void buscar_sinFiltros() {
        var resultado = repository.buscar(null, null, null, null);

        assertEquals(0, resultado.size());

        verify(entityManager).getCriteriaBuilder();
        verify(consulta).getResultList();
        verify(cb, never()).equal(any(), any());
        verify(cb, never()).like(any(), anyString());
    }

    @Test
    void buscar_conEstado() {
        Path<String> estadoPath = mock(Path.class);
        doReturn(estadoPath).when(root).get("estado");

        var resultado = repository.buscar(
                "PENDIENTE", null, null, null
        );

        assertEquals(0, resultado.size());

        verify(cb).equal(estadoPath, "PENDIENTE");
    }

    @Test
    void buscar_conPrioridad() {
        Path<String> prioridadPath = mock(Path.class);
        doReturn(prioridadPath).when(root).get("prioridad");

        var resultado = repository.buscar(
                null, "ALTA", null, null
        );

        assertEquals(0, resultado.size());

        verify(cb).equal(prioridadPath, "ALTA");
    }

    @Test
    void buscar_conTecnico() {
        Path<Object> tecnicoPath = mock(Path.class);
        Path<Long> idTecnicoPath = mock(Path.class);

        doReturn(tecnicoPath).when(root).get("tecnico");
        doReturn(idTecnicoPath).when(tecnicoPath).get("idTecnico");

        var resultado = repository.buscar(
                null, null, 5L, null
        );

        assertEquals(0, resultado.size());

        verify(cb).equal(idTecnicoPath, 5L);
    }

    @Test
    void buscar_conTitulo() {
        Path<String> tituloPath = mock(Path.class);
        Expression<String> tituloLower = mock(Expression.class);

        doReturn(tituloPath).when(root).get("titulo");
        when(cb.lower(tituloPath)).thenReturn(tituloLower);

        var resultado = repository.buscar(
                null, null, null, "  LAPTOP  "
        );

        assertEquals(0, resultado.size());

        verify(cb).lower(tituloPath);
        verify(cb).like(tituloLower, "%laptop%");
    }

    @Test
    void buscar_conTodosLosFiltros() {
        Path<String> estadoPath = mock(Path.class);
        Path<String> prioridadPath = mock(Path.class);
        Path<Object> tecnicoPath = mock(Path.class);
        Path<Long> idTecnicoPath = mock(Path.class);
        Path<String> tituloPath = mock(Path.class);
        Expression<String> tituloLower = mock(Expression.class);

        doReturn(estadoPath).when(root).get("estado");
        doReturn(prioridadPath).when(root).get("prioridad");
        doReturn(tecnicoPath).when(root).get("tecnico");
        doReturn(idTecnicoPath).when(tecnicoPath).get("idTecnico");
        doReturn(tituloPath).when(root).get("titulo");

        when(cb.lower(tituloPath)).thenReturn(tituloLower);

        var resultado = repository.buscar(
                "PENDIENTE", "ALTA", 5L, "LAPTOP"
        );

        assertEquals(0, resultado.size());

        verify(cb).equal(estadoPath, "PENDIENTE");
        verify(cb).equal(prioridadPath, "ALTA");
        verify(cb).equal(idTecnicoPath, 5L);
        verify(cb).like(tituloLower, "%laptop%");
    }

    @Test
    void buscar_ignoraFiltrosVacios() {
        var resultado = repository.buscar(
                "", "   ", null, ""
        );

        assertEquals(0, resultado.size());

        verify(cb, never()).equal(any(), any());
        verify(cb, never()).like(any(), anyString());
    }
}
