package com.pcmonitor.agent.service;

import com.pcmonitor.agent.dto.CpuDTO;
import com.pcmonitor.agent.dto.LoginResponseDTO;
import com.pcmonitor.agent.dto.SistemaOperacionalDTO;
import org.springframework.stereotype.Service;
import com.pcmonitor.agent.client.AutenticacaoClient;
import com.pcmonitor.agent.client.SistemaOperacionalClient;
import com.pcmonitor.agent.dto.LoginRequestDTO;


@Service
public class EnvioSistemaOperacionalService {

    private final AutenticacaoService autenticacaoService;
    private final SistemaOperacionalClient sistemaOperacionalClient;
    private final SistemaOperacionalService sistemaOperacionalService;

    public EnvioSistemaOperacionalService(
            AutenticacaoService autenticacaoService,
            SistemaOperacionalClient sistemaOperacionalClient,
            SistemaOperacionalService sistemaOperacionalService
    ) {
        this.autenticacaoService = autenticacaoService;
        this.sistemaOperacionalClient = sistemaOperacionalClient;
        this.sistemaOperacionalService = sistemaOperacionalService;
    }

    public void sincronizarSistemaOperacional() {

        SistemaOperacionalDTO sistema =
                sistemaOperacionalService.buscarInformacoesSistema();

        String token = autenticacaoService.obterToken();

        sistemaOperacionalClient.enviarSistemaOperacional(sistema, token);
    }
}
