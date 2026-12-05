package com.pcmonitor.agent.controller;

import com.pcmonitor.agent.service.EnvioCpuService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sincronizar/cpu")
public class CpuSincronizacaoController {

    private final EnvioCpuService sistema;

    public CpuSincronizacaoController(EnvioCpuService envioCpuService) {
        this.sistema = envioCpuService;
    }

    @PostMapping
    public void enviarCpu() {
        sistema.sincronizarCpu();
    }
}
