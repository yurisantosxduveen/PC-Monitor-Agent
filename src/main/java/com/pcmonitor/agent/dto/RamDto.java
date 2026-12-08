package com.pcmonitor.agent.dto;

public record RamDto(

        String identificador,
        double memoriaTotal,
        double memoriaDisponivel,
        double memoriaUtilizada,
        double percentualUso,
        String unidade
) {
}
