package it.sp.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import it.sp.model.Lamierino;
import it.sp.repository.LamierinoRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


@Service
public class LamierinoService {

    @Autowired
    private LamierinoRepository lamierinoRepository;

    public Iterable<Lamierino> findAll() {
        return lamierinoRepository.findAll();
    }

    public void save(Lamierino lamierino) {
        lamierinoRepository.save(lamierino);
    }

    public Lamierino findById(Long id) {
        return lamierinoRepository.findById(id).orElse(null);
    }

    public void deleteById(Long id) {
        lamierinoRepository.deleteById(id);
    }
    
    public Page<Lamierino> findByQueryAndFilters(String query, String materiale, Double prezzoMax, Pageable pageable) {
        return lamierinoRepository
            .findByCodiceContainingIgnoreCaseOrDescrizioneContainingIgnoreCaseAndMaterialeContainingIgnoreCaseAndPrezzoMedioLessThanEqual(
                query, query, materiale, prezzoMax, pageable);
    }


}
