package com.epiis.mantenimiento_computadoras.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {

    @GetMapping({"/login", "/dashboard", "/cliente", "/tecnico",
            "/solicitudes", "/solicitudes/{id}/facturacion",
            "/tecnicos", "/clientes", "/equipos", "/servicios"})
    public String index() {
        return "forward:/index.html";
    }
}