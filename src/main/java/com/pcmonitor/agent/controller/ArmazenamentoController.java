package com.pcmonitor.agent.controller;

import com.pcmonitor.agent.dto.ArmazenamentoDTO;
import com.pcmonitor.agent.service.ArmazenamentoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/pc/armazenamento")
public class ArmazenamentoController {

    private final ArmazenamentoService service;

    public ArmazenamentoController(ArmazenamentoService armazenamentoService) {
        this.service = armazenamentoService;
    }

    @GetMapping
    public List<ArmazenamentoDTO> getArmazenamento() {
        return service.buscarArmazenamento();
    }

}
