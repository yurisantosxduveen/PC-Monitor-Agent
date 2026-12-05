package com.pcmonitor.agent.dto;

public record SistemaOperacionalDTO(

        String identificador,
        String nomeComputador,
        String nome,
        String fabricante,
        String versao,
        String arquitetura,
        String usuario,
        double tempoLigadoHoras

) {
}
