package com.example.renteasy.utils;

import com.example.renteasy.models.Annonce;
import com.example.renteasy.models.PeriodeIndisponible;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class LocalDataStore {
    private static LocalDataStore instance;

    private final List<Annonce> annonces = new ArrayList<>();
    private final List<PeriodeIndisponible> periodes = new ArrayList<>();
    private int nextAnnonceId = 4;
    private int nextPeriodeId = 3;

    private LocalDataStore() {
        // Données pré-remplies correspondant exactement à la maquette pour la démo
        annonces.add(new Annonce(
                1, 10, "PlayStation 5",
                "Console PS5 en excellent état, avec 2 manettes et tous les câbles.",
                "Gaming", "Excellent état", 120, 1000, "Marrakech", "", "Disponible"
        ));
        annonces.add(new Annonce(
                2, 10, "Perceuse Bosch",
                "Perceuse sans fil 18V avec coffret de forets complet.",
                "Outils", "Bon état", 80, 300, "Marrakech", "", "Disponible"
        ));
        annonces.add(new Annonce(
                3, 10, "Canon EOS R50",
                "Appareil photo hybride avec objectif 18-45mm.",
                "Électronique", "Comme neuf", 100, 1500, "Marrakech", "", "Suspendue"
        ));

        periodes.add(new PeriodeIndisponible(1, 1, "25/11/2026", "27/11/2026", "Réservation confirmée"));
        periodes.add(new PeriodeIndisponible(2, 1, "05/12/2026", "08/12/2026", "Utilisation personnelle"));
    }

    public static synchronized LocalDataStore getInstance() {
        if (instance == null) {
            instance = new LocalDataStore();
        }
        return instance;
    }

    // --- ANNONCES ---
    public List<Annonce> getAnnonces() {
        return annonces;
    }

    public Annonce getAnnonceById(int id) {
        for (Annonce a : annonces) {
            if (a.getId() == id) return a;
        }
        return null;
    }

    public void addAnnonce(String titre, String description, String categorie,
                           String etat, double prix, double caution,
                           String ville, String photoUri) {
        Annonce nouvelle = new Annonce(
                nextAnnonceId++, 10, titre, description, categorie,
                etat, prix, caution, ville, photoUri, "Disponible"
        );
        annonces.add(0, nouvelle);
    }

    public void updateAnnonce(int id, String titre, String description, String categorie,
                              String etat, double prix, double caution,
                              String ville, String photoUri) {
        for (int i = 0; i < annonces.size(); i++) {
            Annonce old = annonces.get(i);
            if (old.getId() == id) {
                String finalPhoto = (photoUri != null && !photoUri.isEmpty()) ? photoUri : old.getPhotoUrl();
                annonces.set(i, new Annonce(
                        id, old.getProprietaireId(), titre, description, categorie,
                        etat, prix, caution, ville, finalPhoto, old.getStatut()
                ));
                break;
            }
        }
    }

    public void deleteAnnonce(int id) {
        Iterator<Annonce> it = annonces.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == id) {
                it.remove();
                break;
            }
        }
    }

    // --- PÉRIODES INDISPONIBLES ---
    public List<PeriodeIndisponible> getPeriodesForObjet(int objetId) {
        List<PeriodeIndisponible> result = new ArrayList<>();
        for (PeriodeIndisponible p : periodes) {
            if (p.getObjetId() == objetId) {
                result.add(p);
            }
        }
        return result;
    }

    public PeriodeIndisponible addPeriode(int objetId, String dateDebut, String dateFin, String motif) {
        PeriodeIndisponible p = new PeriodeIndisponible(nextPeriodeId++, objetId, dateDebut, dateFin, motif);
        periodes.add(0, p);
        return p;
    }

    public void deletePeriode(int periodeId) {
        Iterator<PeriodeIndisponible> it = periodes.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == periodeId) {
                it.remove();
                break;
            }
        }
    }
}