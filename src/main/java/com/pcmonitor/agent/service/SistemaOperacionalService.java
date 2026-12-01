package com.pcmonitor.agent.service;

import com.pcmonitor.agent.dto.SistemaOperacionalDTO;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;
import oshi.software.os.OperatingSystem;

@Service
public class SistemaOperacionalService {

    SystemInfo sistema =  new SystemInfo();

    OperatingSystem sistemaOperacional = sistema.getOperatingSystem();

    String indicador =
            sistemaOperacional.getManufacturer();

    String nome =
            sistemaOperacional.getFamily();

    String versao =
            sistemaOperacional.getVersionInfo().getVersion();

    int arquitetura =
            sistemaOperacional.getBitness();


    public SistemaOperacionalDTO buscarInformacoesSistema() {
        return new SistemaOperacionalDTO(
                indicador,
                nome,
                versao,
                arquitetura
        );

    }

}
