package it.sp.rest.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import it.sp.model.SpecificheBatteria;
import it.sp.service.SpecificheBatteriaService;

@RestController
@RequestMapping("/api/specifiche")
public class SpecificheBatteriaRestController {

    @Autowired
    private SpecificheBatteriaService specificheService;

    @GetMapping
    public List<SpecificheBatteria> getAll() {
        return specificheService.getAllSpecifiche();
    }

    @GetMapping("/{id}")
    public SpecificheBatteria getById(@PathVariable Long id) {
        return specificheService.getSpecificheById(id);
    }
}
