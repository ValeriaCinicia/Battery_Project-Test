package it.sp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import it.sp.model.PropostaIA;
import it.sp.model.SpecificheBatteria;
import it.sp.model.User;

public interface PropostaIARepository extends JpaRepository<PropostaIA, Long> {
    List<PropostaIA> findBySpecificheBatteria(SpecificheBatteria specifiche);
    
    List<PropostaIA> findByUtenteIsNotNull();
    
    List<PropostaIA> findByUtente(User utente);

	List<PropostaIA> findByUtenteAndNomeContainingIgnoreCase(User user, String nome);


}
