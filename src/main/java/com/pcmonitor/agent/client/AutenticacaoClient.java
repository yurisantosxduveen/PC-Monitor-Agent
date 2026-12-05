package com.pcmonitor.agent.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.pcmonitor.agent.dto.LoginRequestDTO;
import com.pcmonitor.agent.dto.LoginResponseDTO;

@Component
public class AutenticacaoClient {

    private final RestClient restClient;

    public AutenticacaoClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://localhost:2026")
                .build();
    }

    public LoginResponseDTO autenticar(LoginRequestDTO login) {
        return restClient.post()
                .uri("/auth/login")
                .body(login)
                .retrieve()
                .body(LoginResponseDTO.class);
    }
}
