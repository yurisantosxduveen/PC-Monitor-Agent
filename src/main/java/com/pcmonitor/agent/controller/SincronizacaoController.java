package com.pcmonitor.agent.controller;

import com.pcmonitor.agent.service.EnvioSistemaOperacionalService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.node.StringNode;

@RestController
@RequestMapping("/pc/sincronizacao")
public class SincronizacaoController {

    private final EnvioSistemaOperacionalService envioSistemaOperacionalService;

    public SincronizacaoController(
            EnvioSistemaOperacionalService envioSistemaOperacionalService
    ) {
        this.envioSistemaOperacionalService = envioSistemaOperacionalService;
    }

    @PostMapping("/sistema-operacional")
    public String sincronizarSistemaOperacional() {
        envioSistemaOperacionalService.sincronizarSistemaOperacional();

        return "Sistema operacional enviado com sucesso!";
    }

}
