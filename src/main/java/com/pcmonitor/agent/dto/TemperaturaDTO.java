package com.pcmonitor.agent.dto;

public record TemperaturaDTO(

        double temperaturaMaxima,
        double temperaturaMedia,
        String unidade,
        boolean disponivel

) {
}
