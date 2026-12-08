package com.pcmonitor.agent.dto;

public record ArmazenamentoDTO(

        String identificador,
        String nome,
        String pontoMontagem,
        double espacoTotal,
        double espacoDisponivel,
        double espacoUtilizado,
        double porcentualUso,
        String unidade

) {
}
