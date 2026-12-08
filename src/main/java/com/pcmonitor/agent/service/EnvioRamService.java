package com.pcmonitor.agent.service;

import com.pcmonitor.agent.client.RamClient;
import com.pcmonitor.agent.dto.RamDto;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class EnvioRamService {

    private final RamService ramService;
    private final RamClient  ramClient;
    private final AutenticacaoService autenticacaoService;

    public EnvioRamService(RamService ramService, RamClient ramClient, AutenticacaoService autenticacaoService) {
        this.ramService = ramService;
        this.ramClient = ramClient;
        this.autenticacaoService = autenticacaoService;
    }

    public void sincronizarRam() {
        RamDto dto = ramService.buscarMemoriaRam();
        String token = autenticacaoService.obterToken();
        ramClient.enviarRam(dto, token);
    }
}
