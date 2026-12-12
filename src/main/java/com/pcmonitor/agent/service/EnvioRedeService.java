package com.pcmonitor.agent.service;

import com.pcmonitor.agent.client.RedeClient;
import com.pcmonitor.agent.dto.RedeDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EnvioRedeService {

    private final RedeClient redeClient;
    private final RedeService redeService;
    private final AutenticacaoService autenticacaoService;

    public EnvioRedeService(RedeClient redeClient, RedeService redeService, AutenticacaoService autenticacaoService) {
        this.redeClient = redeClient;
        this.redeService = redeService;
        this.autenticacaoService = autenticacaoService;
    }

    public void sincronizarRede() {
        List<RedeDTO> rede = redeService.consultarRede();
        String token = autenticacaoService.obterToken();
        redeClient.enviarRede(rede, token);
    }

}
