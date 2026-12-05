package com.pcmonitor.agent.service;

import com.pcmonitor.agent.dto.SistemaOperacionalDTO;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;
import oshi.software.os.OperatingSystem;

@Service
public class SistemaOperacionalService {

    public SistemaOperacionalDTO buscarInformacoesSistema() {

        SystemInfo sistema =  new SystemInfo();

        OperatingSystem sistemaOperacional = sistema.getOperatingSystem();

        String identificador =
                sistema.getHardware().getComputerSystem().getHardwareUUID();

        String nomeComputador =
                System.getenv("COMPUTERNAME");

        String fabricante =
                sistemaOperacional.getManufacturer();

        String nome =
                sistemaOperacional.getFamily();

        String versao =
                sistemaOperacional.getVersionInfo().getVersion();

        String arquitetura =
                String.valueOf(sistemaOperacional.getBitness());

        String usuario =
                System.getProperty("user.name");

        long tempoLigado =
                sistemaOperacional.getSystemUptime();

        double tempoLigadoHoras =
                Math.round((tempoLigado / 3600.0) * 100.0) / 100.0;

        return new SistemaOperacionalDTO(
                identificador,
                nomeComputador,
                nome,
                fabricante,
                versao,
                arquitetura,
                usuario,
                tempoLigadoHoras
        );

    }

}
