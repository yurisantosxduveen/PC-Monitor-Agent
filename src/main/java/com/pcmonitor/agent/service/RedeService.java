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

    public List<RedeDTO> consultarRede() {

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
                    0.0,
                    0.0
            ));

        }

        return consulta;

    }

}
