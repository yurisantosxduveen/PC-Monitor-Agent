package com.pcmonitor.agent.service;

import com.pcmonitor.agent.client.TemperaturaClient;
import com.pcmonitor.agent.dto.TemperaturaDTO;
import org.springframework.stereotype.Service;

@Service
public class EnvioTemperaturaService {

    private final AutenticacaoService autenticacaoService;
    private final TemperaturaClient temperaturaClient;
    private final TemperaturaService temperaturaService;

    public EnvioTemperaturaService(
            AutenticacaoService autenticacaoService,
            TemperaturaClient temperaturaClient,
            TemperaturaService temperaturaService) {


        this.autenticacaoService = autenticacaoService;
        this.temperaturaClient = temperaturaClient;
        this.temperaturaService = temperaturaService;

    }

    public void sincronizarTemperatura() {

        TemperaturaDTO temperatura = temperaturaService.buscarTemperaturas();
        String token = autenticacaoService.obterToken();
        temperaturaClient.enviarTemperatura(temperatura, token);
    }

}
