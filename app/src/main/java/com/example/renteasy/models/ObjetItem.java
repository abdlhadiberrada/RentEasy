package com.example.renteasy.models;

public class ObjetItem {
    private int id;
    private String titre;
    private String categorie;
    private double prixParJour;
    private double noteMoyenne;
    private String ville;
    private int ordreRecent;
    private int imageResId;
    private String photoUrl;

    public ObjetItem(int id, String titre, String categorie, double prixParJour,
                     double noteMoyenne, String ville, int ordreRecent, int imageResId) {
        this(id, titre, categorie, prixParJour, noteMoyenne, ville, ordreRecent, imageResId, null);
    }

    public ObjetItem(int id, String titre, String categorie, double prixParJour,
                     double noteMoyenne, String ville, int ordreRecent, int imageResId, String photoUrl) {
        this.id = id;
        this.titre = titre;
        this.categorie = categorie;
        this.prixParJour = prixParJour;
        this.noteMoyenne = noteMoyenne;
        this.ville = ville;
        this.ordreRecent = ordreRecent;
        this.imageResId = imageResId;
        this.photoUrl = photoUrl;
    }

    public int getId() { return id; }
    public String getTitre() { return titre; }
    public String getCategorie() { return categorie; }
    public double getPrixParJour() { return prixParJour; }
    public double getNoteMoyenne() { return noteMoyenne; }
    public String getVille() { return ville; }
    public int getOrdreRecent() { return ordreRecent; }
    public int getImageResId() { return imageResId; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
}