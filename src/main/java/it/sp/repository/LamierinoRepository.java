package it.sp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;

import it.sp.model.Lamierino;

public interface LamierinoRepository extends CrudRepository<Lamierino, Long> {

	Page<Lamierino> findByCodiceContainingIgnoreCaseOrDescrizioneContainingIgnoreCaseAndMaterialeContainingIgnoreCaseAndPrezzoMedioLessThanEqual(
		    String codice, String descrizione, String materiale, Double prezzoMax, Pageable pageable);

	
}
