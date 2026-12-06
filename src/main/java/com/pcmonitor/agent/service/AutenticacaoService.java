package com.pcmonitor.agent.service;

import com.pcmonitor.agent.client.AutenticacaoClient;
import com.pcmonitor.agent.dto.LoginRequestDTO;
import com.pcmonitor.agent.dto.LoginResponseDTO;
import org.springframework.stereotype.Service;

@Service
public class AutenticacaoService {

    private  final AutenticacaoClient autenticacaoClient;

    public AutenticacaoService(AutenticacaoClient autenticacaoClient) {
        this.autenticacaoClient = autenticacaoClient;
    }

    private String token;
    private long expiracao;

    public String obterToken() {
        if (token != null && System.currentTimeMillis() < expiracao) {

            System.out.println("Reutilizando token JWT...");

            return token;
        }

        String usuario = System.getenv("PC_MONITOR_USER");
        String senha = System.getenv("PC_MONITOR_PASSWORD");

        if (usuario == null || senha == null || usuario.isBlank() || senha.isBlank()) {
            throw new IllegalStateException(
                    "Credenciais não configuradas nas variáveis de ambiente. "
            );
        }

        LoginRequestDTO login = new LoginRequestDTO(usuario, senha);

        System.out.println("Realizando novo login na API...");

        LoginResponseDTO resposta = autenticacaoClient.autenticar(login);
        token = resposta.token();
        expiracao = System.currentTimeMillis() + 3300000L;

        return token;
    }
}
