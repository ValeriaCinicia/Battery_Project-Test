package it.sp.model;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;

@Entity
@Table(name = "users")
public class User{

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    
	@NotBlank(message = "Name field must not be blank.")
    @Column(nullable = false)
    private String name;
    
    @NotBlank(message = "Surname field must not be blank.")
    @Column(nullable = false)
    private String surname;

    @NotBlank(message = "Email field must not be blank.")
    @Email(message = "Please enter a valid email address.")
    @Column(nullable = false, unique = true)
    private String email;

    @Past(message = "Birth date must be in the past.")
    private LocalDate birthDate;
    
    @OneToMany(mappedBy="autore")
    private List<Review> reviews;
    
    @OneToMany(mappedBy = "utente", cascade = CascadeType.ALL)
    private List<PropostaIA> proposte = new ArrayList<>();
    
    
    
    //collegamento con SpecificheBatteria
    //@OneToOne
    //private SpecificheBatteria specifiche;
        
    public List<PropostaIA> getProposte() {
		return proposte;
	}

	public void setProposte(List<PropostaIA> proposte) {
		this.proposte = proposte;
	}

	public List<Review> getReviews() {
		return reviews;
	}

	public void setReviews(List<Review> reviews) {
		this.reviews = reviews;
	}




	public User(){}

    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }


	@Override
	public int hashCode() {
		return Objects.hash(id);
	}


	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		User other = (User) obj;
		return Objects.equals(id, other.id);
	}

    


}