package com.example.renteasy.models;

public class ReservationItem {
    private final int reservationId;
    private final int proprietaireId;
    private final String objetTitre;
    private final String interlocuteurNom;
    private final String datesTexte;
    private final double prixTotal;
    private final String statut;

    public ReservationItem(
            int reservationId,
            int proprietaireId,
            String objetTitre,
            String interlocuteurNom,
            String datesTexte,
            double prixTotal,
            String statut
    ) {
        this.reservationId = reservationId;
        this.proprietaireId = proprietaireId;
        this.objetTitre = objetTitre;
        this.interlocuteurNom = interlocuteurNom;
        this.datesTexte = datesTexte;
        this.prixTotal = prixTotal;
        this.statut = statut;
    }

    public int getReservationId() {
        return reservationId;
    }

    public int getProprietaireId() {
        return proprietaireId;
    }

    public String getObjetTitre() {
        return objetTitre;
    }

    public String getInterlocuteurNom() {
        return interlocuteurNom;
    }

    public String getDatesTexte() {
        return datesTexte;
    }

    public double getPrixTotal() {
        return prixTotal;
    }

    public String getStatut() {
        return statut;
    }
}