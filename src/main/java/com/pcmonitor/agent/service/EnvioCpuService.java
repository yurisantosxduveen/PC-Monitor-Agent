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

    private final AutenticacaoClient autenticacaoClient;
    private final CpuClient cpuClient;
    private final CpuService cpuService;

    public EnvioCpuService(AutenticacaoClient autenticacaoClient, CpuClient cpuClient, CpuService cpuService) {
        this.autenticacaoClient = autenticacaoClient;
        this.cpuClient = cpuClient;
        this.cpuService = cpuService;
    }

    public void sincronizarCpu() {
        CpuDTO cpu = cpuService.buscarInformacoesCpu();

        System.out.println("UUID da CPU: " + cpu.identificador());

        String usuario = System.getenv("PC_MONITOR_USER");
        String senha = System.getenv("PC_MONITOR_PASSWORD");

        if (usuario == null || senha == null ||
                usuario.isBlank() || senha.isBlank()) {
            throw new IllegalStateException(
                    "Credenciais não configuradas nas variáveis de ambiente."
            );
        }

        LoginRequestDTO login = new LoginRequestDTO(usuario, senha);

        LoginResponseDTO resposta = autenticacaoClient.autenticar(login);

        String token = resposta.token();

        cpuClient.enviarCpu(cpu, token);
    }
}
