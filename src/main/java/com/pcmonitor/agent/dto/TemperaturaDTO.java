package com.pcmonitor.agent.dto;

import java.time.Instant;
import java.util.List;

public record TemperaturaDTO(

        String identificador,
        Double temperaturaMaxima,
        Double temperaturaMinima,
        Double temperaturaMedia,
        Double temperaturaCpuPackage,
        Double temperaturaGpu,
        Double temperaturaGpuHotspot,
        Double temperaturaPlacaMae,
        List<TemperaturaArmazenamentoDTO> temperaturaArmazenamento,
        List<TemperaturaNucleoDTO> temperaturaNucleos,
        String unidade,
        boolean disponivel,
        String fonte,
        Instant dataHoraColeta

) {
}
