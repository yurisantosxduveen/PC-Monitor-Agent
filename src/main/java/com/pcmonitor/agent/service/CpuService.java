package com.pcmonitor.agent.service;

import com.pcmonitor.agent.dto.CpuDTO;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;

@Service
public class CpuService {

    SystemInfo sistema = new SystemInfo();

    public CpuDTO buscarInformacoesCpu() {

        CentralProcessor processador =
                sistema.getHardware().getProcessor();

        CentralProcessor.ProcessorIdentifier identificacao =
                processador.getProcessorIdentifier();

        String identificador =
                sistema.getHardware().getComputerSystem().getHardwareUUID();

        double buscarUsoCpu =
                processador.getSystemCpuLoad(1000L) * 100;

        double porcentualUso =
                Math.round(buscarUsoCpu * 100) / 100.0;

        return new CpuDTO(
                identificador,
                identificacao.getName(),
                identificacao.getVendor(),
                processador.getPhysicalProcessorCount(),
                processador.getLogicalProcessorCount(),
                porcentualUso
        );
    }
}
