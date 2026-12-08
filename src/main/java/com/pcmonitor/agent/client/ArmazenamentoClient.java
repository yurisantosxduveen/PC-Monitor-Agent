package com.pcmonitor.agent.client;

import com.pcmonitor.agent.dto.ArmazenamentoDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.util.List;

@Component
public class ArmazenamentoClient {

    private final RestClient restClient;

    public ArmazenamentoClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://localhost:2026")
                .build();
    }

    public void enviarArmazenamento(
            List<ArmazenamentoDTO> armazenamento, String token) {
        restClient.post()
                .uri("/agent/armazenamento")
                .headers(headers -> headers.setBearerAuth(token))
                .body(armazenamento)
                .retrieve()
                .toBodilessEntity();

    }

}
