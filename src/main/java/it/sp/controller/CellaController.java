package it.sp.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import it.sp.dto.CellaPrezzoDTO;
import it.sp.model.Cella;
import it.sp.model.PropostaIA;
import it.sp.service.CellaService;
import it.sp.service.PropostaIAService;

@Controller
public class CellaController {
	
	@Autowired
	private CellaService cellaService;
	@Autowired
	private PropostaIAService propostaService;
	
	
	
	@GetMapping("/celle")
	public String mostraTutteLeCelle(
			@RequestParam(required = false, defaultValue = "") String tipologia,
			@RequestParam(required = false, defaultValue = "") String rivenditore,
			@RequestParam(required = false, defaultValue = "1000") Double prezzoMax,
			@RequestParam(required = false, defaultValue = "") String query,
			@RequestParam(defaultValue = "0") int page,
			Model model) {

		Pageable pageable = PageRequest.of(page, 6); // 6 elementi per pagina

		Page<Cella> paginaCelle = cellaService.findByQueryAndFilters(query, tipologia, rivenditore, prezzoMax, pageable);

		model.addAttribute("celle", paginaCelle.getContent());
		model.addAttribute("paginaCorrente", page);
		model.addAttribute("totalePagine", paginaCelle.getTotalPages());

		// Manteniamo i filtri per la paginazione
		model.addAttribute("tipologia", tipologia);
		model.addAttribute("rivenditore", rivenditore);
		model.addAttribute("prezzoMax", prezzoMax);
		model.addAttribute("query", query);
		return "/celle";  
	}
	
	@GetMapping("/cella/{id}")
	public String cella(@PathVariable("id") Long cellaId, Model model) {
		Cella cella = this.cellaService.findById(cellaId);
		model.addAttribute("cella", cella);
		return "cella";
	}
	
	@GetMapping("/cellaConveniente/{id}")
	public String cellaConveniente(@PathVariable("id") Long cellaId, Model model) {
		Cella cella = this.cellaService.findById(cellaId);
		model.addAttribute("cella", cella);
		return "cellaConveniente";
	}
	
	//metodo per visualizzare tutte le celle filtrate relative alle proposte
	@GetMapping("/proposte/{id}/celle-compatibili")
	public String mostraCelleCompatibili(@PathVariable("id") Long propostaId, Model model) {
	    Optional<PropostaIA> optionalProposta = propostaService.findById(propostaId);

	    if (optionalProposta.isEmpty()) {
	        model.addAttribute("errore", "Proposta non trovata.");
	        return "errore";
	    }

	    PropostaIA proposta = optionalProposta.get();
	    List<CellaPrezzoDTO> compatibili = cellaService.findCompatibleCellsSortedByTotalPrice(proposta);

	    model.addAttribute("proposta", proposta);
	    model.addAttribute("celleCompatibili", compatibili);
	    return "celle-compatibili";
	}




}
