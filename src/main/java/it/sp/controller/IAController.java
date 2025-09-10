package it.sp.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import it.sp.dto.CellaPrezzoDTO;
import it.sp.model.Cella;
import it.sp.model.Credentials;
import it.sp.model.PropostaIA;
import it.sp.model.SpecificheBatteria;
import it.sp.model.User;
import it.sp.service.CellaService;
import it.sp.service.CredentialsService;
import it.sp.service.IAClient;
import it.sp.service.PropostaIAService;
import it.sp.service.SpecificheBatteriaService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;

@Controller
public class IAController {

    @Autowired
    private IAClient iaClient;

    @Autowired
    private SpecificheBatteriaService specificheBatteriaService;

    @Autowired
    private PropostaIAService propostaService;
    @Autowired
    private CredentialsService credentialsService;
    @Autowired
    private CellaService cellaService;

    @GetMapping("/proposte/json/{id}")
    public ResponseEntity<String> visualizzaJson(@PathVariable Long id) {
        Optional<PropostaIA> proposta = propostaService.findById(id);
        if (proposta.isPresent()) {
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(proposta.get().getJsonData());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/api/proposte/{id}/json")
    @ResponseBody
    public ResponseEntity<String> getJsonData(@PathVariable Long id) {
        Optional<PropostaIA> proposta = propostaService.findById(id);
        return proposta.map(p -> ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(p.getJsonData()))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Riceve le specifiche dal form, invia all’IA e mostra le proposte generate
     */
    @PostMapping("/genera-progetti")
    public String generaProgetti(@Valid @ModelAttribute("specifiche") SpecificheBatteria specifiche,
            BindingResult bindingResult,
            Model model,
            HttpSession session) {

        if (bindingResult.hasErrors()) {
            return "build";
        }

        try {
            // 1. Salva le specifiche nel DB
            specificheBatteriaService.save(specifiche);

            // 2. Invia le specifiche all’IA e riceve più proposte
            List<PropostaIA> proposteIA = iaClient.generaProposte(specifiche);

            // 3. Salva tutte le proposte nel DB e raccoglie gli ID
            List<PropostaIA> proposteSalvate = new ArrayList<>();
            System.out.println("Numero di proposte ricevute: " + proposteIA.size());
            for (PropostaIA proposta : proposteIA) {
                proposta.setSpecificheBatteria(specifiche); // importante per legame
                proposteSalvate.add(propostaService.save(proposta));
                System.out.println("ID salvata: " + proposta.getId());
            }

            // 4. Salva in sessione gli ID delle proposte generate
            List<Long> ids = proposteSalvate.stream().map(PropostaIA::getId).toList();
            session.setAttribute("proposteGenerateIds", ids);

            // 5. Redirect alla pagina delle proposte (che userà gli ID)
            return "redirect:/proposte";

        } catch (HttpClientErrorException | HttpServerErrorException ex) {
            String errorMessage = extractDetailMessage(ex.getResponseBodyAsString());
            model.addAttribute("errorMessage", errorMessage);
            System.out.println("ciao1");
            return "ia-error";
        } catch (Exception e) {
            e.printStackTrace(); // <-- fondamentale!
            model.addAttribute("errorMessage", "An unexpected error occurred while generating proposals.");
            System.out.println("ciao2");
            return "ia-error";
        }

    }

    @SuppressWarnings("unchecked")
    @GetMapping("/proposte")
    public String mostraProposteDaSessione(HttpSession session, Model model) {
        List<Long> ids = (List<Long>) session.getAttribute("proposteGenerateIds");

        if (ids == null || ids.isEmpty()) {
            model.addAttribute("errore", "Nessuna proposta trovata. Per favore genera un nuovo progetto.");
            return "ia-error";
        }

        List<PropostaIA> proposte = propostaService.findAllById(ids);
        List<Cella> tutteLeCelle = (List<Cella>) cellaService.findAll();

        ObjectMapper mapper = new ObjectMapper();
        Map<Long, CellaPrezzoDTO> miglioriCelle = new HashMap<>();

        // Tolleranze (adatta se vuoi)
        final double TOLLERANZA_CAPACITA_PERC = 0.10; // ±10%
        final double TOLLERANZA_TENSIONE_ABS = 0.20;  // ±0.20 V

        for (PropostaIA proposta : proposte) {
            int usedCells;
            Integer capacitaRichiestaMah;
            Double tensioneRichiestaV;

            try {
                // Leggi il JSON della proposta
                JsonNode root = mapper.readTree(proposta.getJsonData());

                // 1) used_cells: resta in data_output
                JsonNode dataOutput = root.path("data_output");
                usedCells = dataOutput.path("used_cells").asInt(-1);
                if (usedCells <= 0) throw new IllegalArgumentException("Valore celle non valido");

                // 2) Vincoli di CELLA: prova prima "battery_parameters" (camelCase), poi fallback a "data_output" (snake_case)
                JsonNode bp = root.path("battery_parameters");

                // ratedCapacity (mAh)
                capacitaRichiestaMah = null;
                if (!bp.isMissingNode()) {
                    capacitaRichiestaMah = parseCapacityToMah(bp.path("ratedCapacity"));
                }
                if (capacitaRichiestaMah == null && !dataOutput.isMissingNode()) {
                    capacitaRichiestaMah = parseCapacityToMah(dataOutput.path("rated_capacity"));
                }

                // nominalVoltage (V)
                tensioneRichiestaV = null;
                if (!bp.isMissingNode()) {
                    tensioneRichiestaV = parseVoltageToV(bp.path("nominalVoltage"));
                }
                if (tensioneRichiestaV == null && !dataOutput.isMissingNode()) {
                    tensioneRichiestaV = parseVoltageToV(dataOutput.path("nominal_voltage"));
                }

            } catch (Exception e) {
                model.addAttribute("errore", "Errore nella lettura dei dati generati dall’IA.");
                return "ia-error";
            }


            // tipologia è opzionale; se non ti serve, puoi ignorarla
         // ... dopo il try/catch, quando hai letto i valori:
            String tipologiaRichiesta = (proposta.getSpecificheBatteria() != null)
                    ? proposta.getSpecificheBatteria().getBatteryType()
                    : null;

            // copie finali per i lambda
            final Integer capReq  = capacitaRichiestaMah;
            final Double  voltReq = tensioneRichiestaV;
            final String  tipoReq = tipologiaRichiesta;

            List<Cella> compatibili = tutteLeCelle.stream()
                .filter(c -> c.getPrezzoMedio() != null)
                .filter(c -> tipologiaMatch(c.getTipologia(), tipoReq))
                .filter(c -> capacitaMatch(c.getCapacita(), capReq, TOLLERANZA_CAPACITA_PERC))
                .filter(c -> tensioneMatch(c.getTensioneNominale(), voltReq, TOLLERANZA_TENSIONE_ABS))
                .toList();


            // Scegli la più economica (tra compatibili, altrimenti tra tutte)
            Cella migliore = null;
            double migliorPrezzoTotale = Double.MAX_VALUE;
            List<Cella> candidate = compatibili.isEmpty() ? tutteLeCelle : compatibili;

            for (Cella cella : candidate) {
                if (cella.getPrezzoMedio() == null) continue;
                double prezzoTotale = usedCells * cella.getPrezzoMedio();
                if (prezzoTotale < migliorPrezzoTotale) {
                    migliorPrezzoTotale = prezzoTotale;
                    migliore = cella;
                }
            }

            if (migliore != null) {
                miglioriCelle.put(proposta.getId(), new CellaPrezzoDTO(migliore, migliorPrezzoTotale, usedCells));
            }
        }

        model.addAttribute("proposte", proposte);
        model.addAttribute("miglioriCelle", miglioriCelle);
        return "proposte";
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

    private boolean tipologiaMatch(String tipologiaCella, String tipologiaRichiesta) {
        if (tipologiaRichiesta == null || tipologiaRichiesta.isBlank()) return true;
        if (tipologiaCella == null) return false;
        return tipologiaCella.equalsIgnoreCase(tipologiaRichiesta.trim());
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



    // metodo per salvataggio proposte preferite
    @PostMapping("/proposte/{id}/salva")
    @ResponseBody
    public ResponseEntity<String> salvaPropostaPreferita(@PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return ResponseEntity
                    .status(302)
                    .header("Location", "/login")
                    .build();
        }

        String username;

        if (authentication instanceof OAuth2AuthenticationToken oauthToken) {
            Map<String, Object> attributes = oauthToken.getPrincipal().getAttributes();
            String email = (String) attributes.get("email");
            String login = (String) attributes.get("login");

            username = (email != null) ? email : login + "@github.local";
        } else {
            username = authentication.getName(); // login tradizionale
        }

        Credentials credentials = credentialsService.getCredentialsByUsername(username);

        if (credentials == null || credentials.getUser() == null) {
            throw new RuntimeException("Utente non trovato per: " + username);
        }

        User currentUser = credentials.getUser();

        Optional<PropostaIA> optionalProposta = propostaService.findById(id);
        if (optionalProposta.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        PropostaIA proposta = optionalProposta.get();

        if (proposta.getUtente() == null) {
            proposta.setUtente(currentUser);
            currentUser.getProposte().add(proposta);
            propostaService.save(proposta);
            return ResponseEntity.ok("salvata");
        } else {
            return ResponseEntity.status(409).body("Già salvata");
        }
    }

    // @GetMapping("/profile/salvate")
    // public String getProposteSalvate(Model model) {
    // List<PropostaIA> proposteSalvate = propostaService.getProposteSalvate();
    // model.addAttribute("proposte", proposteSalvate);
    // return "profile/salvate"; // crea poi salvat.html sotto templates/proposte
    // }

    // metodo per estrarre messaggio dal json
    private String extractDetailMessage(String responseBody) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode json = mapper.readTree(responseBody);
            return json.path("detail").asText("An error occurred during proposal generation.");
        } catch (Exception e) {
            return "Unable to parse error details.";
        }
    }

}