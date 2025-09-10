package it.sp.repository;


import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import it.sp.model.User;
import jakarta.transaction.Transactional;


@Repository
public interface UserRepository extends CrudRepository<User, Long> {

    public List<User> findByEmail(String email);
    
 
    
    @Transactional
	@Modifying
	@Query(value="UPDATE users SET specifiche_id = :idSpecifiche WHERE id = :idUser",nativeQuery=true)
	void updateSpecs(@Param("idUser") Long idUser, @Param("idSpecifiche") Long idSpecifiche);
}