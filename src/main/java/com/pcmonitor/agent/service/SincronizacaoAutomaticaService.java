package com.pcmonitor.agent.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class SincronizacaoAutomaticaService {

    private final EnvioSistemaOperacionalService sistemaOperacional;
    private final EnvioCpuService sistemaCpu;
    private boolean computadorCadastrado = false;

    public SincronizacaoAutomaticaService(EnvioSistemaOperacionalService sistemaOperacional, EnvioCpuService sistemaCpu) {
        this.sistemaOperacional = sistemaOperacional;
        this.sistemaCpu= sistemaCpu;
    }

    @Scheduled(fixedDelay = 10000)
    public void sincronizarComputador() {

        if (!computadorCadastrado) {
            sistemaOperacional.sincronizarSistemaOperacional();
            computadorCadastrado = true;
        }

        sistemaCpu.sincronizarCpu();
    }

}
