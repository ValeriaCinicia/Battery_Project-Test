package it.sp.model;

import java.util.Objects;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
public class Lamierino {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotBlank
    private String codice;

    @NotBlank
    private String materiale;

    /*@NotNull
    private Double spessore; // in mm
    
    @NotNull
    private Double lunghezza;  //in metri
    
    @NotNull
    private Double larghezza;  //in mm*/
    
    private String optimal;
    
    private String acceptable;
    
    private String poor;
    //@NotNull
    private Double prezzoMedio;
    
    //@NotBlank
    private String descrizione;
    
    //private String rivenditore;
    
    private String urlImage;
    


	public String getUrlImage() {
		return urlImage;
	}

	public void setUrlImage(String urlImage) {
		this.urlImage = urlImage;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getCodice() {
		return codice;
	}

	public void setCodice(String codice) {
		this.codice = codice;
	}

	public String getMateriale() {
		return materiale;
	}

	public void setMateriale(String materiale) {
		this.materiale = materiale;
	}

	

	public String getOptimal() {
		return optimal;
	}

	public void setOptimal(String optimal) {
		this.optimal = optimal;
	}

	public String getAcceptable() {
		return acceptable;
	}

	public void setAcceptable(String acceptable) {
		this.acceptable = acceptable;
	}

	public String getPoor() {
		return poor;
	}

	public void setPoor(String poor) {
		this.poor = poor;
	}

	public Double getPrezzoMedio() {
		return prezzoMedio;
	}

	public void setPrezzoMedio(Double prezzoMedio) {
		this.prezzoMedio = prezzoMedio;
	}

	public String getDescrizione() {
		return descrizione;
	}

	public void setDescrizione(String descrizione) {
		this.descrizione = descrizione;
	}

	@Override
	public int hashCode() {
		return Objects.hash(codice, id);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Lamierino other = (Lamierino) obj;
		return Objects.equals(codice, other.codice) && Objects.equals(id, other.id);
	}

    
}
