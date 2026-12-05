package com.pcmonitor.agent.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.pcmonitor.agent.dto.SistemaOperacionalDTO;

@Component
public class SistemaOperacionalClient {

    private final RestClient restClient;

    public SistemaOperacionalClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://localhost:2026")
                .build();

    }

    public void enviarSistemaOperacional(SistemaOperacionalDTO sistema) {
        restClient.post()
                .uri("/agent/sistema-operacional")
                .body(sistema)
                .retrieve()
                .toBodilessEntity();
    }

    public void enviarSistemaOperacional(
            SistemaOperacionalDTO sistema,
            String token

    )
    {

        restClient.post()
                .uri("/agent/sistema-operacional")
                .header("Authorization", "Bearer " + token)
                .body(sistema)
                .retrieve()
                .toBodilessEntity();

    }
}
