package com.pcmonitor.agent.service;

import com.pcmonitor.agent.client.AutenticacaoClient;
import com.pcmonitor.agent.dto.LoginRequestDTO;
import com.pcmonitor.agent.dto.LoginResponseDTO;
import com.pcmonitor.agent.exception.AutenticacaoEmEsperaException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

@Service
public class AutenticacaoService {

    private final AutenticacaoClient autenticacaoClient;

    public AutenticacaoService(AutenticacaoClient autenticacaoClient) {
        this.autenticacaoClient = autenticacaoClient;
    }

    private String token;
    private long expiracao;
    private long proximaTentativa;

    public synchronized String obterToken() {

        if (token != null && System.currentTimeMillis() < expiracao) {

            System.out.println("Reutilizando token JWT...");

            return token;
        }

        if (System.currentTimeMillis() < proximaTentativa) {
            throw new AutenticacaoEmEsperaException(
                    "Aguardando intervalo para uma nova tentativa de autenticação."
            );
        }

        String usuario = System.getenv("PC_MONITOR_USER");
        String senha = System.getenv("PC_MONITOR_PASSWORD");

        if (usuario == null || senha == null || usuario.isBlank() || senha.isBlank()) {
            throw new IllegalStateException(
                    "Credenciais não configuradas nas variáveis de ambiente."
            );
        }

        try {

            LoginRequestDTO login = new LoginRequestDTO(usuario, senha);

            System.out.println("Realizando novo login na API...");

            LoginResponseDTO resposta = autenticacaoClient.autenticar(login);

            token = resposta.token();
            expiracao = System.currentTimeMillis() + 3300000L;

            return token;

        } catch (HttpClientErrorException.TooManyRequests e) {

            proximaTentativa = System.currentTimeMillis() + 300000L;

            throw e;

        } catch (RestClientException e) {

            proximaTentativa = System.currentTimeMillis() + 60000L;

            throw e;
        }
    }

    public synchronized void invalidarToken() {
        token = null;
        expiracao = 0;
    }
}