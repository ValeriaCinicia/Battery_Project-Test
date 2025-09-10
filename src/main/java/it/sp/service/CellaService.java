package it.sp.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import it.sp.dto.CellaPrezzoDTO;
import it.sp.model.Cella;
import it.sp.model.PropostaIA;
import it.sp.repository.CellaRepository;

@Service
public class CellaService {

    @Autowired
    private CellaRepository cellaRepository;

    public Iterable<Cella> findAll() {
        return cellaRepository.findAll();
    }

    public void save(Cella cella) {
        cellaRepository.save(cella);
    }

    public Cella findById(Long id) {
        return cellaRepository.findById(id).orElse(null);
    }

    public void deleteById(Long id) {
        cellaRepository.deleteById(id);
    }
    
    public void saveAll(List<Cella> celle) {
        cellaRepository.saveAll(celle);
    }
    
    public Page<Cella> findByQueryAndFilters(String query, String tipologia, String rivenditore, Double prezzoMax, Pageable pageable) {
        return cellaRepository
            .findByCodiceContainingIgnoreCaseOrDescrizioneContainingIgnoreCaseAndTipologiaContainingIgnoreCaseAndRivenditoreContainingIgnoreCaseAndPrezzoMedioLessThanEqual(
                query, query, tipologia, rivenditore, prezzoMax, pageable);
    }

    public List<CellaPrezzoDTO> findCompatibleCellsSortedByTotalPrice(PropostaIA proposta) {
        List<CellaPrezzoDTO> risultati = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();

        // Tolleranze
        final double TOLLERANZA_CAPACITA_PERC = 0.10;
        final double TOLLERANZA_TENSIONE_ABS = 0.20;

        try {
            JsonNode root = mapper.readTree(proposta.getJsonData());

            // used_cells rimane in data_output
            JsonNode dataOutput = root.path("data_output");
            int usedCells = dataOutput.path("used_cells").asInt(-1);
            if (usedCells <= 0) return risultati;

            // Vincoli di cella: prima battery_parameters (camelCase), poi fallback a data_output (snake_case)
            JsonNode bp = root.path("battery_parameters");

            Integer capacitaRichiestaMah = null;
            if (!bp.isMissingNode()) {
                capacitaRichiestaMah = parseCapacityToMah(bp.path("ratedCapacity"));
            }
            if (capacitaRichiestaMah == null && !dataOutput.isMissingNode()) {
                capacitaRichiestaMah = parseCapacityToMah(dataOutput.path("rated_capacity"));
            }

            Double tensioneRichiestaV = null;
            if (!bp.isMissingNode()) {
                tensioneRichiestaV = parseVoltageToV(bp.path("nominalVoltage"));
            }
            if (tensioneRichiestaV == null && !dataOutput.isMissingNode()) {
                tensioneRichiestaV = parseVoltageToV(dataOutput.path("nominal_voltage"));
            }

            // (Opzionale) tipologia: se vuoi forzare 18650 ecc.
            String tipologiaRichiesta = null;
            if (!bp.isMissingNode()) {
                tipologiaRichiesta = bp.path("batteryType").asText(null);
            }

            for (Cella cella : cellaRepository.findAll()) {
                if (cella.getPrezzoMedio() == null) continue;

                // Filtri di compatibilità
                if (tipologiaRichiesta != null && !tipologiaRichiesta.isBlank()) {
                    String tip = cella.getTipologia();
                    if (tip == null || !tip.equalsIgnoreCase(tipologiaRichiesta)) continue;
                }
                if (!capacitaMatch(cella.getCapacita(), capacitaRichiestaMah, TOLLERANZA_CAPACITA_PERC)) continue;
                if (!tensioneMatch(cella.getTensioneNominale(), tensioneRichiestaV, TOLLERANZA_TENSIONE_ABS)) continue;

                double prezzoTotale = usedCells * cella.getPrezzoMedio();
                risultati.add(new CellaPrezzoDTO(cella, prezzoTotale, usedCells));
            }

            // Ordina per prezzo totale crescente
            risultati.sort(Comparator.comparingDouble(CellaPrezzoDTO::getPrezzoTotale));

        } catch (Exception e) {
            e.printStackTrace();
        }

        return risultati;
    }

    /* ----------------- Helper parsing & match ----------------- */

    // Accetta: numero (3000) o stringa ("3000 mAh", "3.0Ah", "3Ah", "3,0 Ah")
    // Ritorna mAh oppure null se mancante/illeggibile
    private Integer parseCapacityToMah(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) return null;

        if (node.isNumber()) {
            // Considero questo numero già in mAh
            int val = node.asInt();
            return val > 0 ? val : null;
        }

        String s = node.asText("").trim();
        if (s.isEmpty()) return null;
        s = s.replace(",", ".").toLowerCase();

        // mAh
        java.util.regex.Matcher mMah = java.util.regex.Pattern
            .compile("(\\d+(?:\\.\\d+)?)\\s*m\\s*ah").matcher(s);
        if (mMah.find()) {
            double v = Double.parseDouble(mMah.group(1));
            int mAh = (int)Math.round(v);
            return mAh > 0 ? mAh : null;
        }

        // Ah -> converti in mAh
        java.util.regex.Matcher mAh = java.util.regex.Pattern
            .compile("(\\d+(?:\\.\\d+)?)\\s*ah").matcher(s);
        if (mAh.find()) {
            double vAh = Double.parseDouble(mAh.group(1));
            int mAhVal = (int)Math.round(vAh * 1000.0);
            return mAhVal > 0 ? mAhVal : null;
        }

        // Numero nudo -> assume mAh
        java.util.regex.Matcher mNum = java.util.regex.Pattern
            .compile("^(\\d+(?:\\.\\d+)?)$").matcher(s);
        if (mNum.find()) {
            int mAhVal = (int)Math.round(Double.parseDouble(mNum.group(1)));
            return mAhVal > 0 ? mAhVal : null;
        }
        return null;
    }

    // Accetta numero (3.6) o stringa ("3.6 V", "3,6V")
    private Double parseVoltageToV(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) return null;

        if (node.isNumber()) {
            double v = node.asDouble();
            return v > 0 ? v : null;
        }

        String s = node.asText("").trim();
        if (s.isEmpty()) return null;
        s = s.replace(",", ".").toLowerCase();

        java.util.regex.Matcher mV = java.util.regex.Pattern
            .compile("(\\d+(?:\\.\\d+)?)\\s*v").matcher(s);
        if (mV.find()) {
            double v = Double.parseDouble(mV.group(1));
            return v > 0 ? v : null;
        }

        java.util.regex.Matcher mNum = java.util.regex.Pattern
            .compile("^(\\d+(?:\\.\\d+)?)$").matcher(s);
        if (mNum.find()) {
            double v = Double.parseDouble(mNum.group(1));
            return v > 0 ? v : null;
        }
        return null;
    }

    private boolean capacitaMatch(Double double1, Integer capacitaRichiestaMah, double tollPerc) {
        if (capacitaRichiestaMah == null || capacitaRichiestaMah <= 0) return true;
        if (double1 == null || double1 <= 0) return false;
        double min = capacitaRichiestaMah * (1.0 - tollPerc);
        double max = capacitaRichiestaMah * (1.0 + tollPerc);
        return double1 >= min && double1 <= max;
    }

    private boolean tensioneMatch(Double tensioneCellaV, Double tensioneRichiestaV, double tollAbs) {
        if (tensioneRichiestaV == null || tensioneRichiestaV <= 0) return true;
        if (tensioneCellaV == null || tensioneCellaV <= 0) return false;
        return Math.abs(tensioneCellaV - tensioneRichiestaV) <= tollAbs;
    }




   
}
