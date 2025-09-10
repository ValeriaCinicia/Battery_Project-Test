package it.sp.rest.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import it.sp.model.Cella;
import it.sp.service.CellaService;

@RestController
@RequestMapping("/api/celle")
public class CellaRestController {

    @Autowired
    private CellaService cellaService;

    @PostMapping
    public ResponseEntity<String> salvaCelle(@RequestBody List<Cella> celle) {
        cellaService.saveAll(celle);
        return ResponseEntity.ok("Celle salvate nel database");
    }
}
