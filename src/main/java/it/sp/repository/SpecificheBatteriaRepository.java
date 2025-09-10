package it.sp.repository;

import org.springframework.data.jpa.repository.JpaRepository;


import org.springframework.stereotype.Repository;

import it.sp.model.SpecificheBatteria;


@Repository
public interface  SpecificheBatteriaRepository extends JpaRepository <SpecificheBatteria, Long> {
	

}
