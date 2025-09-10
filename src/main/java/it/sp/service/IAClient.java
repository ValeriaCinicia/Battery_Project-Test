package it.sp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.sp.dto.SpecificheRequestDTO;
import it.sp.model.PropostaIA;
import it.sp.model.SpecificheBatteria;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class IAClient {

    private final RestTemplate restTemplate;

    @Value("${ai.api.url}")
    private String iaApiUrl;

    @Value("${proposte.glb.storage-path}")
    private String glbStoragePath;

    public IAClient(RestTemplateBuilder builder) {
        this.restTemplate = builder.build();
    }

    public List<PropostaIA> generaProposte(SpecificheBatteria specifiche) {
        SpecificheRequestDTO dto = new SpecificheRequestDTO();
        dto.setProgettoId(specifiche.getId());
        dto.setBatteryType(specifiche.getBatteryType());
        dto.setTotalVoltage(specifiche.getTotalVoltage());
        dto.setTotalBatteryCurrent(specifiche.getTotalBatteryCurrent());
        dto.setRatedCapacity(specifiche.getRatedCapacity());
        dto.setMaxDischarge(specifiche.getMaxDischarge());
        dto.setNominalVoltage(specifiche.getNominalVoltage());
        dto.setMaxChargeVoltage(specifiche.getMaxChargeVoltage());
        dto.setChargingCurrent(specifiche.getChargingCurrent());
        dto.setDisegnoJson(specifiche.getDisegnoJson());

        try {
            ObjectMapper mapper = new ObjectMapper();
            byte[] jsonBytes = mapper.writeValueAsBytes(dto);

            ByteArrayResource resource = new ByteArrayResource(jsonBytes) {
                @Override
                public String getFilename() {
                    return "specifiche.json";
                }
            };

            HttpHeaders fileHeaders = new HttpHeaders();
            fileHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            fileHeaders.setContentDispositionFormData("file", resource.getFilename());
            HttpEntity<ByteArrayResource> fileEntity = new HttpEntity<>(resource, fileHeaders);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", fileEntity);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            ResponseEntity<byte[]> response = restTemplate.exchange(
                    iaApiUrl + "/genera-progetti",
                    HttpMethod.POST,
                    requestEntity,
                    byte[].class);

            Map<Integer, String> jsonMap = new HashMap<>();
            Map<Integer, byte[]> glbMap = new HashMap<>();

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(response.getBody()))) {
                    ZipEntry entry;
                    while ((entry = zis.getNextEntry()) != null) {
                        String name = entry.getName();
                        if (name.matches("fullOutput_\\d+\\.json")) {
                            int index = Integer.parseInt(name.replaceAll("\\D+", ""));
                            jsonMap.put(index, new String(zis.readAllBytes()));
                        } else if (name.matches("battery3D_\\d+\\.glb")) {
                            int index = Integer.parseInt(name.replaceAll("\\D+", ""));
                            glbMap.put(index, zis.readAllBytes());
                        }
                        zis.closeEntry();
                    }
                }
            }

            List<PropostaIA> proposte = new ArrayList<>();

            for (Map.Entry<Integer, String> entry : jsonMap.entrySet()) {
                int index = entry.getKey();
                String json = entry.getValue();

                PropostaIA proposta = new PropostaIA();
                proposta.setSpecificheBatteria(specifiche);
                proposta.setJsonData(json);
                proposta.setNome("Proposta " + (index + 1));

                try {
                    JsonNode root = mapper.readTree(json);
                    JsonNode dataOutput = root.get("data_output");
                    if (dataOutput != null) {
                        int s = dataOutput.get("S").asInt();
                        int p = dataOutput.get("P").asInt();
                        double vTot = dataOutput.get("v_tot").asDouble();
                        double ahTot = dataOutput.get("ah_tot").asDouble();
                        int used = dataOutput.get("used_cells").asInt();

                        String descrizione = String.format(
                                "• Configuration: %d cells in series (S)<br>• Configuration: %d in parallel (P)<br>• Total voltage: %.1f V<br>• Total capacity: %.1f mAh<br>• Cells used: %d",
                                s, p, vTot, ahTot, used);
                        proposta.setDescrizione(descrizione);
                    } else {
                        proposta.setDescrizione("Generata da IA (nessun dato tecnico)");
                    }
                } catch (Exception e) {
                    proposta.setDescrizione("Errore parsing JSON");
                }

                if (glbMap.containsKey(index)) {
                    String fileName = UUID.randomUUID() + ".glb";
                    Path path = Paths.get(glbStoragePath, fileName);
                    Files.write(path, glbMap.get(index));
                    proposta.setGlbUrl("/glb/" + fileName);
                }

                proposte.add(proposta);
            }

            return proposte;

        } catch (IOException e) {
            throw new RuntimeException("Errore nella comunicazione con l’IA", e);
        }
    }

    // Parser semplificato per estrarre nome e descrizione dal JSON
    @SuppressWarnings("unused")
    private String estraiCampoDaJson(String json, String campo) {
        try {
            int start = json.indexOf("\"" + campo + "\"");
            if (start == -1)
                return "";
            int valueStart = json.indexOf(":", start) + 1;
            int valueEnd = json.indexOf(",", valueStart);
            if (valueEnd == -1)
                valueEnd = json.indexOf("}", valueStart);
            return json.substring(valueStart, valueEnd).replaceAll("[\"{}]", "").trim();
        } catch (Exception e) {
            return "";
        }
    }
}