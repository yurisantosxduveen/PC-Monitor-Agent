package com.pcmonitor.agent.dto;

public record CpuDTO(

        String identificador,
        String nome,
        String fabricante,
        int nucleosFisicos,
        int nucleosLogicos,
        double porcentualUso
) {
}
