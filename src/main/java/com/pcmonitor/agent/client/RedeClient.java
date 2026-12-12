package com.pcmonitor.agent.client;

import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import com.pcmonitor.agent.dto.RamDto;
import com.pcmonitor.agent.dto.RedeDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class RedeClient {

    private final RestClient restClient;

    public RedeClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://localhost:2026")
                .build();
    }

    public void enviarRede(List<RedeDTO> rede, String token) {
        restClient.post()
                .uri("/agent/rede")
                .headers(headers -> headers.setBearerAuth(token))
                .body(rede)
                .retrieve()
                .toBodilessEntity();
    }

}
