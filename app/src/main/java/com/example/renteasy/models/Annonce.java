package com.example.renteasy.models;

import java.io.Serializable;

public class Annonce implements Serializable {
    private int id;
    private int proprietaireId;
    private String titre;
    private String description;
    private String categorie;
    private String etat;
    private double prixParJour;
    private double caution;
    private String ville;
    private String photoUrl;
    private String statut; // "Disponible", "Suspendue"

    public Annonce(int id, int proprietaireId, String titre, String description,
                   String categorie, String etat, double prixParJour,
                   double caution, String ville, String photoUrl, String statut) {
        this.id = id;
        this.proprietaireId = proprietaireId;
        this.titre = titre;
        this.description = description;
        this.categorie = categorie;
        this.etat = etat;
        this.prixParJour = prixParJour;
        this.caution = caution;
        this.ville = ville;
        this.photoUrl = photoUrl;
        this.statut = statut;
    }

    public int getId() { return id; }
    public int getProprietaireId() { return proprietaireId; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public String getCategorie() { return categorie; }
    public String getEtat() { return etat; }
    public double getPrixParJour() { return prixParJour; }
    public double getCaution() { return caution; }
    public String getVille() { return ville; }
    public String getPhotoUrl() { return photoUrl; }
    public String getStatut() { return statut; }

    public void setStatut(String statut) { this.statut = statut; }
}