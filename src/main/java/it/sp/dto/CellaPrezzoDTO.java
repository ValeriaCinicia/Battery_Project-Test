package it.sp.dto;

import it.sp.model.Cella;

public class CellaPrezzoDTO {
    private Cella cella;
    private double prezzoTotale;
    private int numeroCelle;

    public CellaPrezzoDTO(Cella cella, double prezzoTotale, int numeroCelle) {
        this.cella = cella;
        this.prezzoTotale = prezzoTotale;
        this.numeroCelle = numeroCelle;
    }

    public Cella getCella() {
        return cella;
    }

    public double getPrezzoTotale() {
        return prezzoTotale;
    }

    public int getNumeroCelle() {
        return numeroCelle;
    }
}

