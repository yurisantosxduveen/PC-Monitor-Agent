package com.pcmonitor.agent.dto;

public record SistemaOperacionalDTO(

        String indicador,
        String nome,
        String versao,
        int arquitetura

) {
}
