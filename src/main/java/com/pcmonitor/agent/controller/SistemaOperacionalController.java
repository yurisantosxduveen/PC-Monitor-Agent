package com.pcmonitor.agent.controller;

import com.pcmonitor.agent.dto.SistemaOperacionalDTO;
import com.pcmonitor.agent.service.SistemaOperacionalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pc/sistema-operacional")
public class SistemaOperacionalController {

    private final SistemaOperacionalService service;

    public SistemaOperacionalController(SistemaOperacionalService sistemaOperacionalService) {
        this.service = sistemaOperacionalService;
    }

    @GetMapping
    public SistemaOperacionalDTO sistemaOperacional() {
        return service.buscarInformacoesSistema();
    }

}
