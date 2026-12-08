package com.pcmonitor.agent.service;

import com.pcmonitor.agent.dto.RamDto;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;

@Service
public class RamService {

    SystemInfo sistema =  new SystemInfo();

    public RamDto buscarMemoriaRam() {

        HardwareAbstractionLayer hardware = sistema.getHardware();

        GlobalMemory memoria = hardware.getMemory();

        long total = memoria.getTotal();

        long disponivel = memoria.getAvailable();

        long utilizada =  total - disponivel;

        double totalGB = total / (1024.0 * 1024.0* 1024.0);

        double disponivelGB = disponivel / (1024.0 * 1024.0* 1024.0);

        double utilizadaGB = utilizada / (1024.0 * 1024.0* 1024.0);

        double percentualUso = 0.0;

        if (totalGB > 0) {
            percentualUso = (utilizadaGB * 100.0) / totalGB;
        }

        return new RamDto(

                hardware.getComputerSystem().getHardwareUUID(),
                Math.round(totalGB * 100.0) / 100.0,
                Math.round(disponivelGB * 100.0) / 100.0,
                Math.round(utilizadaGB * 100.0) / 100.0,
                Math.round(percentualUso * 100.0) / 100.0,
                "GB"
        );
    }
}
