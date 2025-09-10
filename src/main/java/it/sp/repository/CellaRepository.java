package it.sp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;

import it.sp.model.Cella;

public interface CellaRepository extends CrudRepository<Cella, Long> {
		

	Page<Cella> findByCodiceContainingIgnoreCaseOrDescrizioneContainingIgnoreCaseAndTipologiaContainingIgnoreCaseAndRivenditoreContainingIgnoreCaseAndPrezzoMedioLessThanEqual(
			String query, String query2, String tipologia, String rivenditore, Double prezzoMax, Pageable pageable);
	

}

