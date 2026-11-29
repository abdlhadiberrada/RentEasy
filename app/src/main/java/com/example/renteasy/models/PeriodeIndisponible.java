package com.example.renteasy.models;

import java.io.Serializable;

public class PeriodeIndisponible implements Serializable {
    private int id;
    private int objetId;
    private String dateDebut; // Format: "dd/MM/yyyy"
    private String dateFin;   // Format: "dd/MM/yyyy"
    private String motif;     // ex: "Maintenance", "Utilisation personnelle", "Réservée"

    public PeriodeIndisponible(int id, int objetId, String dateDebut, String dateFin, String motif) {
        this.id = id;
        this.objetId = objetId;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.motif = motif;
    }

    public int getId() { return id; }
    public int getObjetId() { return objetId; }
    public String getDateDebut() { return dateDebut; }
    public String getDateFin() { return dateFin; }
    public String getMotif() { return motif; }
}