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

    private final AutenticacaoClient autenticacaoClient;
    private final SistemaOperacionalClient sistemaOperacionalClient;
    private final SistemaOperacionalService sistemaOperacionalService;

    public EnvioSistemaOperacionalService(
            AutenticacaoClient autenticacaoClient,
            SistemaOperacionalClient sistemaOperacionalClient,
            SistemaOperacionalService sistemaOperacionalService
    ) {
        this.autenticacaoClient = autenticacaoClient;
        this.sistemaOperacionalClient = sistemaOperacionalClient;
        this.sistemaOperacionalService = sistemaOperacionalService;
    }

    public void sincronizarSistemaOperacional() {

        SistemaOperacionalDTO sistema =
                sistemaOperacionalService.buscarInformacoesSistema();

        String usuario = System.getenv("PC_MONITOR_USER");
        String senha = System.getenv("PC_MONITOR_PASSWORD");

        System.out.println("Usuário configurado: " + (usuario != null && !usuario.isBlank()));
        System.out.println("Senha configurada: " + (senha != null && !senha.isBlank()));

        if (usuario == null || senha == null ||
                usuario.isBlank() || senha.isBlank()) {
            throw new IllegalStateException(
                    "Credenciais não configuradas nas variáveis de ambiente."
            );
        }

        LoginRequestDTO login = new LoginRequestDTO(usuario, senha);

        LoginResponseDTO resposta =
                autenticacaoClient.autenticar(login);

        String token = resposta.token();

        sistemaOperacionalClient.enviarSistemaOperacional(sistema, token);
    }
}
