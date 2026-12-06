package com.pcmonitor.agent.service;

import com.pcmonitor.agent.client.AutenticacaoClient;
import com.pcmonitor.agent.client.CpuClient;
import com.pcmonitor.agent.dto.LoginResponseDTO;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.pcmonitor.agent.dto.CpuDTO;
import com.pcmonitor.agent.dto.LoginRequestDTO;

@Service
public class EnvioCpuService {

    private final AutenticacaoService autenticacaoService;
    private final CpuClient cpuClient;
    private final CpuService cpuService;

    public EnvioCpuService(AutenticacaoService autenticacaoService, CpuClient cpuClient, CpuService cpuService) {
        this.autenticacaoService = autenticacaoService;
        this.cpuClient = cpuClient;
        this.cpuService = cpuService;
    }

    public void sincronizarCpu() {
        CpuDTO cpu = cpuService.buscarInformacoesCpu();

        System.out.println("UUID da CPU: " + cpu.identificador());

        String token = autenticacaoService.obterToken();

        cpuClient.enviarCpu(cpu, token);
    }
}
