package it.sp.model;

import java.util.Objects;

import jakarta.persistence.*;

@Entity
public class PropostaIA {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String nome;

    private String descrizione;

    @Column(columnDefinition = "TEXT")
    private String jsonData; // Contenuto del file .json (disegno e specifiche tecniche)

    private String glbUrl; // URL per accedere al file .glb (es: /glb/123abc.glb)

    @ManyToOne
    @JoinColumn(name = "specifiche_id")
    private SpecificheBatteria specificheBatteria;
    
    @ManyToOne
    @JoinColumn(name = "utente_id")
    private User utente;


    // Getter & Setter
    
    public User getUtente() {
        return utente;
    }

    public void setUtente(User utente) {
        this.utente = utente;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    public String getJsonData() {
        return jsonData;
    }

    public void setJsonData(String jsonData) {
        this.jsonData = jsonData;
    }

    public String getGlbUrl() {
        return glbUrl;
    }

    public void setGlbUrl(String glbUrl) {
        this.glbUrl = glbUrl;
    }

    public SpecificheBatteria getSpecificheBatteria() {
        return specificheBatteria;
    }

    public void setSpecificheBatteria(SpecificheBatteria specificheBatteria) {
        this.specificheBatteria = specificheBatteria;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        PropostaIA other = (PropostaIA) obj;
        return Objects.equals(id, other.id);
    }
}
