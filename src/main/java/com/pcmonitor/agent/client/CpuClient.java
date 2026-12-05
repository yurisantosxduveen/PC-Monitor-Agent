package com.pcmonitor.agent.client;

import com.pcmonitor.agent.dto.CpuDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CpuClient {

    private final RestClient restClient;

    public CpuClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://localhost:2026")
                .build();

    }

    public void enviarCpu(CpuDTO cpu, String token) {

        restClient.post()
                .uri("/agent/cpu")
                .header("Authorization", "Bearer " + token)
                .body(cpu)
                .retrieve()
                .toBodilessEntity();
    }


}
