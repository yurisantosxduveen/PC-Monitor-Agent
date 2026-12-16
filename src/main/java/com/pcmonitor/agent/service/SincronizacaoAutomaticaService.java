package com.pcmonitor.agent.service;

import com.pcmonitor.agent.exception.AutenticacaoEmEsperaException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

@Service
public class SincronizacaoAutomaticaService {

    private final EnvioSistemaOperacionalService sistemaOperacional;
    private final EnvioCpuService sistemaCpu;
    private final EnvioRamService sistemaRam;
    private final EnvioArmazenamentoService armazenamento;
    private final EnvioRedeService envioRedeService;
    private final EnvioTemperaturaService envioTemperaturaService;
    private final AutenticacaoService autenticacao;
    private boolean computadorCadastrado = false;

    public SincronizacaoAutomaticaService(
            EnvioSistemaOperacionalService sistemaOperacional,
            EnvioCpuService sistemaCpu, EnvioRamService sistemaRam,
            EnvioArmazenamentoService armazenamento,
            EnvioRedeService envioRedeService,
            EnvioTemperaturaService envioTemperaturaService,
            AutenticacaoService autenticacao) {

        this.sistemaOperacional = sistemaOperacional;
        this.sistemaCpu= sistemaCpu;
        this.sistemaRam = sistemaRam;
        this.armazenamento = armazenamento;
        this.envioRedeService = envioRedeService;
        this.envioTemperaturaService = envioTemperaturaService;
        this.autenticacao = autenticacao;

    }

    @Scheduled(fixedDelay = 10000)
    public void sincronizarComputador() {

        try {

            if (!computadorCadastrado) {
                sistemaOperacional.sincronizarSistemaOperacional();
                computadorCadastrado = true;
            }

            sistemaCpu.sincronizarCpu();
            sistemaRam.sincronizarRam();
            armazenamento.sincronizarArmazenamento();
            envioRedeService.sincronizarRede();
            envioTemperaturaService.sincronizarTemperatura();

        } catch (HttpClientErrorException.Unauthorized e) {

            autenticacao.invalidarToken();
            computadorCadastrado = false;

            System.out.println("Erro 401: realizando nova autenticação na proxima sincronização");

        } catch (HttpClientErrorException.TooManyRequests e) {
            computadorCadastrado = false;

            System.out.println("Erro 429: limite de requisições atingido.");
        } catch (RestClientException e) {
            computadorCadastrado = false;
            System.out.println("falha na sincronização: " + e.getMessage());
        } catch (AutenticacaoEmEsperaException e) {
            System.out.println(e.getMessage());
        }


    }
}
