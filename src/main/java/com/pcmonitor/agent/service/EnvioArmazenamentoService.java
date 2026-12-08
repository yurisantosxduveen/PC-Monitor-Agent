package com.pcmonitor.agent.service;

import com.pcmonitor.agent.client.ArmazenamentoClient;
import com.pcmonitor.agent.dto.ArmazenamentoDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EnvioArmazenamentoService {

    private final AutenticacaoService autenticacaoService;
    private final ArmazenamentoClient armazenamentoClient;
    private final ArmazenamentoService armazenamentoService;

    public EnvioArmazenamentoService(AutenticacaoService autenticacaoService, ArmazenamentoClient armazenamentoClient, ArmazenamentoService armazenamentoService) {
        this.autenticacaoService = autenticacaoService;
        this.armazenamentoClient = armazenamentoClient;
        this.armazenamentoService = armazenamentoService;
    }

    public void sincronizarArmazenamento() {
        List<ArmazenamentoDTO> armazenamento = armazenamentoService.buscarArmazenamento();
        String token = autenticacaoService.obterToken();
        armazenamentoClient.enviarArmazenamento(armazenamento, token);
    }
}
