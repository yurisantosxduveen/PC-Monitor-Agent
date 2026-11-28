package com.pcmonitor.agent.dto;

public record RamDto(
        double memoriaTotal,
        double memoriaDisponivel,
        double memoriaUtilizada,
        double percentualUso
) {
}
