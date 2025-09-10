package it.sp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;

import org.springframework.data.domain.Pageable;
import org.springframework.ui.Model;

import it.sp.model.Cella;
import it.sp.model.Lamierino;
import it.sp.service.LamierinoService;

@Controller
public class LamierinoController {

    @Autowired
    private LamierinoService lamierinoService;

    @GetMapping("/lamierini")
    public String mostraTuttiILamierini(
            @RequestParam(required = false, defaultValue = "") String materiale,
            @RequestParam(required = false, defaultValue = "1000") Double prezzoMax,
            @RequestParam(required = false, defaultValue = "") String query,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Pageable pageable = PageRequest.of(page, 6);
        Page<Lamierino> pagina = lamierinoService.findByQueryAndFilters(query,materiale, prezzoMax, pageable);

        model.addAttribute("lamierini", pagina.getContent());
        model.addAttribute("paginaCorrente", page);
        model.addAttribute("totalePagine", pagina.getTotalPages());
        model.addAttribute("materiale", materiale);
        model.addAttribute("prezzoMax", prezzoMax);
        model.addAttribute("query", query);

        return "lamierini";
    }
    
	@GetMapping("/lamierino/{id}")
	public String lamierino(@PathVariable("id") Long lamierinoId, Model model) {
		Lamierino lamierino = this.lamierinoService.findById(lamierinoId);
		model.addAttribute("lamierino", lamierino);
		return "lamierino";
	}
}
