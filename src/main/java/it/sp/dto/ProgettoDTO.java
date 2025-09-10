package it.sp.dto;

public class ProgettoDTO {
    private String nome;
    private String descrizione;
    private String disegnoJson; // solo se vuoi estrarlo separato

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

    public String getDisegnoJson() {
        return disegnoJson;
    }
    public void setDisegnoJson(String disegnoJson) {
        this.disegnoJson = disegnoJson;
    }
}
