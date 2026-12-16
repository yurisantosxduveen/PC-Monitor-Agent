package com.pcmonitor.agent.service;

import com.pcmonitor.agent.dto.TemperaturaArmazenamentoDTO;
import com.pcmonitor.agent.dto.TemperaturaDTO;
import com.pcmonitor.agent.dto.TemperaturaNucleoDTO;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;

@Service
public class TemperaturaService {

    private final SystemInfo sistema = new SystemInfo();

    private final ObjectMapper mapper = new ObjectMapper();

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();


    private JsonNode consultarSensores() throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8085/data.json"))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Erro ao consultar sensores. Status: "
                    + response.statusCode());
        }

        try {
            JsonNode dados = mapper.readTree(response.body());

            if (dados == null
                    || dados.isNull()
                    || !dados.isObject()
                    || !dados.path("Children").isArray()) {

                throw new IOException("Estrutura JSON dos sensores inválida.");

            }

            return dados;

        }catch (JacksonException e) {
            throw new IOException("Erro ao consultar sensores.", e);
        }
    }

    private String buscarIdentificador() {
        return sistema.getHardware()
                .getComputerSystem()
                .getHardwareUUID();
    }

    private Double converterTemperatura(String valor) {

        if (valor == null || valor.isBlank()) {
            return null;
        }

        try {
            double temperatura = Double.parseDouble(
                    valor.replace("°C", "")
                            .replace(",", ".")
                            .trim()
            );

            return Double.isFinite(temperatura) ? temperatura : null;

        }catch (NumberFormatException e) {
            return null;
        }
    }

    private void coletarSensoresTemperatura(
            JsonNode node,
            List<JsonNode> sensores
    ) {
        if (node == null || node.isNull()) {
            return;
        }

        String sensorID = node.path("SensorId").asText();

        if (sensorID.contains("/temperature/")) {
            sensores.add(node);
        }

        for (JsonNode filho : node.path("Children")) {
            coletarSensoresTemperatura(filho, sensores);
        }
    }

    private List<JsonNode> buscarSensoresTemperatura()
            throws IOException, InterruptedException {

        JsonNode dados = consultarSensores();

        List<JsonNode> sensores = new ArrayList<>();

        coletarSensoresTemperatura(dados, sensores);

        return sensores;
    }

    private Double buscarTemperaturaPorNome(
            List<JsonNode> sensores,
            String componente,
            String nome
    ) {

        for (JsonNode sensor : sensores) {

            String sensorId = sensor.path("SensorId").asText();

            String nomeSensor = sensor.path("Text").asText();

            if (sensorId.startsWith(componente) && nomeSensor.equalsIgnoreCase(nome)) {

                return converterTemperatura(sensor.path("Value").asText());
            }
        }

        return null;

    }

    private boolean isSensorCpu(JsonNode sensor) {

        String sensorId = sensor.path("SensorId").asText();

        return sensorId.startsWith("/intelcpu/") || sensorId.startsWith("/amdcpu/");
    }

    private List<JsonNode> filtrarSensoresCpu(
            List<JsonNode> sensores
    ) {

        List<JsonNode> sensoresCpu = new ArrayList<>();

        for (JsonNode sensor : sensores) {

            if (isSensorCpu(sensor)) {
                sensoresCpu.add(sensor);
            }
        }

        return sensoresCpu;

    }

    private Double extrairTemperaturaMaxima(
            List<JsonNode> sensoresCpu
    ) {

        return buscarTemperaturaPorNome(
                sensoresCpu, "/intelcpu/", "Core Max"
        );

    }

    private Double extrairTemperaturaMedia(
            List<JsonNode> sensoresCpu
    ) {
        return buscarTemperaturaPorNome(
                sensoresCpu, "/intelcpu/", "Core Average"
        );

    }

    private Double extrairTemperaturaCpuPackage(
            List<JsonNode> sensoresCpu
    ) {

        return buscarTemperaturaPorNome(
                sensoresCpu, "/intelcpu/", "CPU Package"
        );

    }

    private Double extrairTemperaturaMinima(
            List<JsonNode> sensoresCpu
    ){

        Double temperaturaMinima = null;

        for (JsonNode sensor : sensoresCpu) {

            String nomeSensor = sensor.path("Text").asText();

            if (nomeSensor.matches("CPU Core #\\d+")) {

                Double temperatura = converterTemperatura(
                        sensor.path("Value").asText()
                );

            if (temperatura != null) {

                if (temperaturaMinima == null || temperatura < temperaturaMinima) {
                    temperaturaMinima = temperatura;
                }
            }

            }
        }

        return temperaturaMinima;
    }

    private List<TemperaturaNucleoDTO> extrairTemperaturasNucleos(
            List<JsonNode> sensoresCpu
    ) {

        List<TemperaturaNucleoDTO> nucleos = new ArrayList<>();

        for (JsonNode sensor : sensoresCpu) {

            String nomeSensor = sensor.path("Text").asText();

            if (nomeSensor.matches("CPU Core #\\d+")) {
                int numeroNucleo = Integer.parseInt(
                        nomeSensor.replace("CPU Core #", "")
                );

                Double temperatura = converterTemperatura(
                        sensor.path("Value").asText()
                );

            if (temperatura != null) {

                nucleos.add(new TemperaturaNucleoDTO(
                        numeroNucleo,
                        temperatura
                ));
            }

            }
        }

        return nucleos;
    }

    private boolean isSensorGpu(JsonNode sensor) {

        String sensorId = sensor.path("SensorId").asText();

        return sensorId.startsWith("/gpu-intel/") || sensorId.startsWith("/gpu-nvidia/") || sensorId.startsWith("/gpu-amd/");
    }

    private List<JsonNode> filtrarSensoresGpu(
            List<JsonNode> sensores
    ) {

        List<JsonNode> sensoresGpu = new ArrayList<>();

        for (JsonNode sensor : sensores) {

            if (isSensorGpu(sensor)) {
                 sensoresGpu.add(sensor);
            }
        }

        return sensoresGpu;

    }

    private Double extrairTemperaturaGpu(
            List<JsonNode> sensoresGpu,
            String identificadorGpu
    ) {

        for (JsonNode sensor : sensoresGpu) {

            String nomeSensor = sensor.path("Text").asText();
            String identificadorSensor = extrairIdentificadorGpu(sensor);

            if (nomeSensor.equalsIgnoreCase("GPU Core")
                            && identificadorGpu != null
                            && identificadorGpu.equals(identificadorSensor)
            ) {

                Double temperatura = converterTemperatura(
                        sensor.path("Value").asText()
                );

                if (temperatura != null) {
                    return temperatura;
                }
            }
        }

        return null;
    }

    private Double extrairTemperaturaGpuHotspot(
            List<JsonNode> sensoresGpu,
            String identificadorGpu
    ) {

        for (JsonNode sensor : sensoresGpu) {

            String nomeSensor = sensor.path("Text").asText();
            String idendificadorSensor = extrairIdentificadorGpu(sensor);

            if (nomeSensor.equalsIgnoreCase("GPU Hot Spot")
                    && idendificadorSensor != null
                    && idendificadorSensor.equals(identificadorGpu)
            ) {
                Double temperatura = converterTemperatura(
                        sensor.path("Value").asText()
                );

                if (temperatura != null) {
                    return temperatura;
                }
            }
        }

        return null;

    }

    private String extrairIdentificadorGpu(
            JsonNode sensor
    ) {

       String sensorId = sensor.path("SensorId").asText();

       int indice = sensorId.indexOf("/temperature/");


       if (indice == -1) {
           return null;
       }

       return sensorId.substring(0, indice);

    }

    private String selecionarGpuPrincipal(
            List<JsonNode> sensoresGpu
    ) {

        for (JsonNode sensor : sensoresGpu) {
            String nomeSensor = sensor.path("Text").asText();

            if (nomeSensor.equalsIgnoreCase("GPU Core")) {

                Double temperatura = converterTemperatura(
                    sensor.path("Value").asText()
                );

                String identificador = extrairIdentificadorGpu(sensor);

                if (temperatura != null && identificador != null) {
                    return identificador;
                }
            }

        }

        return null;
    }

    private boolean isSensorPlacaMae(JsonNode sensor) {

        String sensorId = sensor.path("SensorId").asText();

        return sensorId.startsWith("/lpc/it")
                || sensorId.startsWith("/lpc/nct")
                || sensorId.startsWith("/lpc/f718")
                || sensorId.startsWith("/lpc/w836");

    }

    private List<JsonNode> filtrarSensoresPlacaMae(
            List<JsonNode> sensores
    ){

        List<JsonNode> sensoresPlacaMae = new ArrayList<>();

        for (JsonNode sensor : sensores) {

            if (isSensorPlacaMae(sensor)) {
                sensoresPlacaMae.add(sensor);
            }
        }

        return sensoresPlacaMae;

    }

    private Double extrairTemperaturaPlacaMae(
            List<JsonNode> sensoresPlacaMae
    ) {

        for (JsonNode sensor : sensoresPlacaMae) {

            String nomeSensor = sensor.path("Text").asText();

            if (nomeSensor.equalsIgnoreCase("Motherboard")
                    || nomeSensor.equalsIgnoreCase("System")
            ) {
                Double temperatura = converterTemperatura(
                        sensor.path("Value").asText()
                );

                if (temperatura != null) {
                    return temperatura;
                }
            }

        }

        return null;
    }

    private boolean isSensorArmazenamento(JsonNode sensor) {

        String sensorId = sensor.path("SensorId").asText();

        return sensorId.startsWith("/hdd/")
                || sensorId.startsWith("/ssd/")
                || sensorId.startsWith("/nvme/");
    }

    private List<JsonNode> filtrarSensoresArmazenamento(
            List<JsonNode> sensores
    ) {

        List<JsonNode> sensoresArmazenamento = new ArrayList<>();

        for (JsonNode sensor : sensores) {

            if (isSensorArmazenamento(sensor)) {
                sensoresArmazenamento.add(sensor);
            }

        }

        return sensoresArmazenamento;
    }

    private String extrairIdentificadorArmazenamento(
            JsonNode sensor
    ) {

        String sensorId = sensor.path("SensorId").asText();

        int indice = sensorId.indexOf("/temperature/");

        if (indice == -1) {
            return null;
        }

        return sensorId.substring(0, indice);
    }

    private Double extrairTemperaturaArmazenamento(
            List<JsonNode> sensoresArmazenamento,
            String identificadorArmazenamento
    ) {

        for (JsonNode sensor : sensoresArmazenamento) {

            String nomeSensor = sensor.path("Text").asText();

            String identificadorSensor = extrairIdentificadorArmazenamento(sensor);

            if (nomeSensor.equalsIgnoreCase("Temperature")
                    && identificadorArmazenamento != null
                    && identificadorArmazenamento.equals(identificadorSensor)) {

                Double temperatura = converterTemperatura(
                        sensor.path("Value").asText()
                );

                if (temperatura != null) {
                    return temperatura;
                }
                
            }

        }

        return null;

    }

    private List<TemperaturaArmazenamentoDTO> extrairTemperaturasArmazenamento(
            List<JsonNode> sensoresArmazenamento,
            JsonNode dados
    ) {

        List<TemperaturaArmazenamentoDTO> temperaturas = new ArrayList<>();

        Set<String> identificadores = new HashSet<>();

        for (JsonNode sensor : sensoresArmazenamento) {

            String identificador = extrairIdentificadorArmazenamento(sensor);

            if (identificador != null) {
                identificadores.add(identificador);
            }
        }

        for (String identificador : identificadores) {

            Double temperatura = extrairTemperaturaArmazenamento(
                    sensoresArmazenamento,
                    identificador
            );

            if (temperatura != null) {

                String nome =  buscarNomeArmazenamento(dados, identificador);

                if (nome == null) {
                    nome = identificador;
                }


                temperaturas.add(new TemperaturaArmazenamentoDTO(
                        nome,
                        temperatura
                ));
            }

        }

        return temperaturas;

    }

    private String buscarNomeArmazenamento(
            JsonNode node,
            String identificadorArmazenamento
    ) {

        if (node == null || node.isNull()) {
            return null;
        }

        String hardwareId = node.path("HardwareId").asText();

        if (identificadorArmazenamento != null && identificadorArmazenamento.equals(hardwareId)) {

            String nome = node.path("Text").asText();

            if (nome != null && !nome.isBlank()) {
                return nome;
            }

        }

        for (JsonNode filho : node.path("Children")) {


            String resultado = buscarNomeArmazenamento(filho, identificadorArmazenamento);

            if (resultado != null) {
                return resultado;
            }

        }

        return  null;

    }

    public TemperaturaDTO buscarTemperaturas() {

        String identificador = buscarIdentificador();
        String unidade = "°C";
        String fonte = "Libre Hardware Monitor";

        try {

            JsonNode dados = consultarSensores();

            List<JsonNode> sensores = new ArrayList<>();

            coletarSensoresTemperatura(dados, sensores);

            List<JsonNode> sensoresCpu = filtrarSensoresCpu(sensores);
            List<JsonNode> sensoresGpu = filtrarSensoresGpu(sensores);
            List<JsonNode> sensoresPlacaMae = filtrarSensoresPlacaMae(sensores);
            List<JsonNode> sensoresArmazenamento = filtrarSensoresArmazenamento(sensores);

            Double temperaturaMaxima = extrairTemperaturaMaxima(sensoresCpu);
            Double temperaturaMinima = extrairTemperaturaMinima(sensoresCpu);
            Double temperaturaMedia = extrairTemperaturaMedia(sensoresCpu);
            Double temperaturaCpuPackage = extrairTemperaturaCpuPackage(sensoresCpu);

            List<TemperaturaNucleoDTO> temperaturaNucleos = extrairTemperaturasNucleos(sensoresCpu);

            String identificadorGpu = selecionarGpuPrincipal(sensoresGpu);
            Double temperaturaGpu = extrairTemperaturaGpu(sensoresGpu, identificadorGpu);
            Double temperaturaGpuHotspot = extrairTemperaturaGpuHotspot(sensoresGpu, identificadorGpu);
            Double temperaturaPlacaMae = extrairTemperaturaPlacaMae(sensoresPlacaMae);

            List<TemperaturaArmazenamentoDTO> temperaturaArmazenamento = extrairTemperaturasArmazenamento(sensoresArmazenamento, dados);

            boolean disponivel = temperaturaMaxima != null
                    || temperaturaMedia != null
                    || temperaturaMinima != null
                    || temperaturaCpuPackage != null
                    || temperaturaGpu != null
                    || temperaturaGpuHotspot != null
                    || temperaturaPlacaMae != null
                    || !temperaturaNucleos.isEmpty()
                    || !temperaturaArmazenamento.isEmpty();

            Instant dataHoraColeta = Instant.now();

            return new TemperaturaDTO(
                    identificador,
                    temperaturaMaxima,
                    temperaturaMinima,
                    temperaturaMedia,
                    temperaturaCpuPackage,
                    temperaturaGpu,
                    temperaturaGpuHotspot,
                    temperaturaPlacaMae,
                    temperaturaArmazenamento,
                    temperaturaNucleos,
                    unidade,
                    disponivel,
                    fonte,
                    dataHoraColeta
            );

        }catch (IOException e) {
            return criarTemperaturaIndisponivel(identificador, unidade, fonte);

        }catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            return criarTemperaturaIndisponivel(identificador, unidade, fonte);
        }

    }

    private TemperaturaDTO criarTemperaturaIndisponivel(
            String identificador,
            String unidade,
            String fonte
    ) {

        return new TemperaturaDTO(
                identificador,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                List.of(),
                unidade,
                false,
                fonte,
                Instant.now()
        );

    }


}

