package it.sp.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.sp.model.PropostaIA;
import it.sp.model.SpecificheBatteria;
import it.sp.model.User;
import it.sp.repository.PropostaIARepository;
import jakarta.validation.Valid;

@Service
public class PropostaIAService {
	
	@Autowired
    private PropostaIARepository propostaIARepository;

	public Optional<PropostaIA> findById(Long id) {
		return this.propostaIARepository.findById(id);
	}
	

	public List<PropostaIA> findBySpecificheBatteria(@Valid SpecificheBatteria specifiche) {
		return this.propostaIARepository.findBySpecificheBatteria(specifiche);
	}

	public PropostaIA save(PropostaIA proposta) {
		return propostaIARepository.save(proposta);
		
	}
	
	public List<PropostaIA> getProposteSalvate() {
	    return propostaIARepository.findByUtenteIsNotNull();
	}
	
	public List<PropostaIA> findAllById(List<Long> ids) {
	    return propostaIARepository.findAllById(ids);
	}
	
	public List<PropostaIA> getProposteByUtente(User utente) {
	    return propostaIARepository.findByUtente(utente);
	}
	
	public List<PropostaIA> getProposteSalvateByNome(User user, String nome) {
	    return propostaIARepository.findByUtenteAndNomeContainingIgnoreCase(user, nome);
	}

	public List<PropostaIA> getProposteByUser(User user) {
	    return propostaIARepository.findByUtente(user);
	}





}