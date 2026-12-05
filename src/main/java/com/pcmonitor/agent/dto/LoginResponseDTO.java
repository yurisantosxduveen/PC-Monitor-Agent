package com.pcmonitor.agent.dto;

public record LoginResponseDTO(

        String usuario,
        String permissao,
        String tipo,
        String token

) {
}
