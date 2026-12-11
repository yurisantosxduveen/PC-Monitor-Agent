package com.pcmonitor.agent.dto;

public record RedeDTO(

        String identificador,
        String nome,
        String nomeExibicao,
        String enderecoMac,
        String[] ipv4,
        String[] ipv6,
        boolean conectada,
        long bytesRecebidos,
        long bytesEnviados,
        long velocidadeLink,
        double downloadMbps,
        double uploadMbps
) {
}
