package com.pcmonitor.agent.service;

import com.pcmonitor.agent.dto.RedeDTO;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;
import oshi.hardware.NetworkIF;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RedeService {

    private final SystemInfo systemInfo =  new SystemInfo();
    private final Map<String, HistoricoRede> historicoRede = new ConcurrentHashMap<>();

    private record HistoricoRede(

            long bytesRecebidos,
            long bytesEnviados,
            long tempoColeta

    ) {
    }

    public synchronized List<RedeDTO> consultarRede() {

        List<RedeDTO> consulta = new ArrayList<>();

        String identificador = systemInfo.getHardware()
                .getComputerSystem()
                .getHardwareUUID();

        for (NetworkIF rede : systemInfo.getHardware().getNetworkIFs()) {

            rede.updateAttributes();

            String nome = rede.getName();
            String nomeExibicao = rede.getDisplayName();
            String enderecoMac = rede.getMacaddr();
            String[] ipv4 = rede.getIPv4addr();
            String[] ipv6 = rede.getIPv6addr();

            boolean conectado = rede.getIfOperStatus() == NetworkIF.IfOperStatus.UP;

            long bytesRecebidos = rede.getBytesRecv();
            long bytesEnviados = rede.getBytesSent();
            long velocidadeLink = rede.getSpeed();

            long tempoAtual = System.nanoTime();
            String chaveInterface = nome + ":" + enderecoMac;
            HistoricoRede anterior = historicoRede.get(chaveInterface);

            double downloadMbps = 0.0;
            double uploadMbps = 0.0;

            if (anterior != null) {
                long diferencaTempo = tempoAtual - anterior.tempoColeta();
                double segundos = diferencaTempo / 1_000_000_000.0;

                if (segundos > 0) {

                    long diferencaRecebidos = bytesRecebidos - anterior.bytesRecebidos();

                    if (diferencaRecebidos >= 0) {

                        downloadMbps = (diferencaRecebidos * 8.0) / segundos / 1_000_000.0;

                    }

                    long diferencaEnviados = bytesEnviados - anterior.bytesEnviados();

                    if (diferencaEnviados >= 0) {

                        uploadMbps = (diferencaEnviados * 8.0) / segundos / 1_000_000.0;

                    }

                }

            }

            historicoRede.put(chaveInterface, new HistoricoRede(bytesRecebidos, bytesEnviados, tempoAtual));

            consulta.add(new RedeDTO(
                    identificador,
                    nome,
                    nomeExibicao,
                    enderecoMac,
                    ipv4,
                    ipv6,
                    conectado,
                    bytesRecebidos,
                    bytesEnviados,
                    velocidadeLink,
                    downloadMbps,
                    uploadMbps
            ));

        }

        return consulta;

    }

}
