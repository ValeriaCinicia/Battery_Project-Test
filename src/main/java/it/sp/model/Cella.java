package it.sp.model;

import java.util.Objects;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
public class Cella {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @JsonProperty("codice")
    private String codice;

    @JsonProperty("tipologia")
    private String tipologia;

    @JsonProperty("capacita")
    private Double capacita; // in Ah

    @JsonProperty("tensioneNominale")
    private Double tensioneNominale; // in Volt

    @JsonProperty("prezzoMedio")
    private Double prezzoMedio;

    @JsonProperty("descrizione")
    private String descrizione;

    @JsonProperty("rivenditore")
    private String rivenditore;

    @JsonProperty("urlImage")
    private String urlImage;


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

    public String getTipologia() {
        return tipologia;
    }

    public void setTipologia(String tipologia) {
        this.tipologia = tipologia;
    }

    public Double getCapacita() {
        return capacita;
    }

    public void setCapacita(Double capacita) {
        this.capacita = capacita;
    }

    public Double getTensioneNominale() {
        return tensioneNominale;
    }

    public void setTensioneNominale(Double tensioneNominale) {
        this.tensioneNominale = tensioneNominale;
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

    public String getRivenditore() {
        return rivenditore;
    }

    public void setRivenditore(String rivenditore) {
        this.rivenditore = rivenditore;
    }

    public String getUrlImage() {
        return urlImage;
    }

    public void setUrlImage(String urlImage) {
        this.urlImage = urlImage;
    }



    @Override
    public int hashCode() {
        return Objects.hash(codice, id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Cella other = (Cella) obj;
        return Objects.equals(codice, other.codice) && Objects.equals(id, other.id);
    }
}
