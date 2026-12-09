package com.epiis.mantenimiento_computadoras.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.epiis.mantenimiento_computadoras.dto.request.CategoriaEquipoRequestDTO;
import com.epiis.mantenimiento_computadoras.dto.response.CategoriaEquipoResponseDTO;
import com.epiis.mantenimiento_computadoras.entity.CategoriaEquipo;
import com.epiis.mantenimiento_computadoras.service.CategoriaEquipoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/categorias-equipo")
public class CategoriaEquipoController {

    private final CategoriaEquipoService categoriaService;

    public CategoriaEquipoController(CategoriaEquipoService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public ResponseEntity<List<CategoriaEquipoResponseDTO>> listarTodos() {
        List<CategoriaEquipoResponseDTO> categorias = categoriaService.listarTodos()
                .stream()
                .map(this::convertirDTO)
                .toList();

        return ResponseEntity.ok(categorias);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaEquipoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(convertirDTO(categoriaService.buscarPorId(id)));
    }

    @PostMapping
    public ResponseEntity<CategoriaEquipoResponseDTO> registrar(
            @Valid @RequestBody CategoriaEquipoRequestDTO dto) {

        CategoriaEquipo categoria = new CategoriaEquipo();
        categoria.setNombre(dto.nombre());
        categoria.setDescripcion(dto.descripcion());

        CategoriaEquipo guardada = categoriaService.guardar(categoria);

        return ResponseEntity.status(HttpStatus.CREATED).body(convertirDTO(guardada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        categoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private CategoriaEquipoResponseDTO convertirDTO(CategoriaEquipo categoria) {
        return new CategoriaEquipoResponseDTO(
                categoria.getIdCategoria(),
                categoria.getNombre(),
                categoria.getDescripcion()
        );
    }
}