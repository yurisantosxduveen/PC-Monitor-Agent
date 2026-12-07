package com.pcmonitor.agent.client;

import com.pcmonitor.agent.dto.RamDto;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class RamClient {

    private final RestClient restClient;

    public RamClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://localhost:2026")
                .build();
    }

    public void enviarRam(RamDto ram, String token) {
        restClient.post()
                .uri("/agent/ram")
                .headers(headers -> headers.setBearerAuth(token))
                .body(ram)
                .retrieve()
                .toBodilessEntity();
    }
}
