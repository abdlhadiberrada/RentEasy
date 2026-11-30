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

    // Constructeur court (compatibilité MainActivity)
    public ObjetItem(int id, String titre, double prixParJour, double noteMoyenne, String ville) {
        this(id, titre, "Général", prixParJour, noteMoyenne, ville, 0, 0);
    }

    // Constructeur complet (CatalogueActivity & FavorisActivity)
    public ObjetItem(int id, String titre, String categorie, double prixParJour,
                     double noteMoyenne, String ville, int ordreRecent, int imageResId) {
        this.id = id;
        this.titre = titre;
        this.categorie = categorie;
        this.prixParJour = prixParJour;
        this.noteMoyenne = noteMoyenne;
        this.ville = ville;
        this.ordreRecent = ordreRecent;
        this.imageResId = imageResId;
    }

    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getCategorie() {
        return categorie;
    }

    public double getPrixParJour() {
        return prixParJour;
    }

    public double getNoteMoyenne() {
        return noteMoyenne;
    }

    public String getVille() {
        return ville;
    }

    public int getOrdreRecent() {
        return ordreRecent;
    }

    public int getImageResId() {
        return imageResId;
    }
}