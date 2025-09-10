package it.sp.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.sp.model.SpecificheBatteria;
import it.sp.repository.SpecificheBatteriaRepository;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class SpecificheBatteriaService {
	@Autowired
    private SpecificheBatteriaRepository specificheBatteriaRepository;
	
	public void save(SpecificheBatteria specs) {
        this.specificheBatteriaRepository.save(specs);
    }

	public List<SpecificheBatteria> getAllSpecifiche() {
        return StreamSupport
        		.stream(this.specificheBatteriaRepository.findAll().spliterator(), false)
        		.collect(Collectors.toList());
    }

	public SpecificheBatteria getSpecificheById(Long id) {
        return this.specificheBatteriaRepository.findById(id).orElse(null);
    }
}
