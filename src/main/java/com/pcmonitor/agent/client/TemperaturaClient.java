package com.pcmonitor.agent.client;

import com.pcmonitor.agent.dto.TemperaturaDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class TemperaturaClient {

    private final RestClient restClient;

    public TemperaturaClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://localhost:2026")
                .build();
    }

    public void enviarTemperatura(TemperaturaDTO dto, String token) {
            restClient.post()
                    .uri("/agent/temperatura")
                    .headers(headers -> headers.setBearerAuth(token))
                    .body(dto)
                    .retrieve()
                    .toBodilessEntity();
    }
}
