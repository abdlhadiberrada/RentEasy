package com.example.renteasy.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DemandesRecuesActivity extends AppCompatActivity {

    private ListView lvDemandesRecues;
    private ProgressBar progressBarDemandes;
    private TextView tvDemandesVides;

    private boolean actionEnCours = false;
    private final List<DemandeRecueItem> demandes = new ArrayList<>();
    private final List<String> libellesDemandes = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_demandes_recues);

        initViews();
        configurerListeners();
        chargerDemandesRecues();
    }

    private void initViews() {
        lvDemandesRecues = findViewById(R.id.lvDemandesRecues);
        progressBarDemandes = findViewById(R.id.progressBarDemandes);
        tvDemandesVides = findViewById(R.id.tvDemandesVides);

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                libellesDemandes
        );
        lvDemandesRecues.setAdapter(adapter);
    }

    private void configurerListeners() {
        // Clic simple sur une demande -> ouvrir ReservationDetailActivity avec reservationId
        lvDemandesRecues.setOnItemClickListener((parent, view, position, id) -> {
            if (actionEnCours || position < 0 || position >= demandes.size()) {
                return;
            }
            DemandeRecueItem item = demandes.get(position);
            Intent intent = new Intent(DemandesRecuesActivity.this, ReservationDetailActivity.class);
            intent.putExtra("reservationId", item.reservationId);
            startActivity(intent);
        });

        // Appui long sur une demande -> proposer Accepter ou Refuser avec confirmation AlertDialog
        lvDemandesRecues.setOnItemLongClickListener((parent, view, position, id) -> {
            if (actionEnCours || position < 0 || position >= demandes.size()) {
                return true;
            }
            afficherChoixAction(demandes.get(position));
            return true;
        });
    }

    private void chargerDemandesRecues() {
        progressBarDemandes.setVisibility(View.VISIBLE);
        tvDemandesVides.setVisibility(View.GONE);

        // TODO : remplacer par l'appel API REST (via le package network/) pour récupérer
        // les demandes reçues par le propriétaire connecté (objet, locataire, dates, prix, statut).
        mainHandler.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            demandes.clear();
            libellesDemandes.clear();

            for (DemandeRecueItem item : demandes) {
                libellesDemandes.add(formaterDemande(item));
            }

            adapter.notifyDataSetChanged();
            progressBarDemandes.setVisibility(View.GONE);
            tvDemandesVides.setVisibility(demandes.isEmpty() ? View.VISIBLE : View.GONE);
        }, 150);
    }

    private String formaterDemande(DemandeRecueItem item) {
        return String.format(
                Locale.getDefault(),
                "%s | Locataire : %s\nDates : %s | Prix : %.2f MAD (%s)",
                item.objet,
                item.locataire,
                item.dates,
                item.prix,
                item.statut
        );
    }

    private void afficherChoixAction(DemandeRecueItem item) {
        String[] actions = {"Accepter", "Refuser"};
        new AlertDialog.Builder(this)
                .setTitle("Traiter la demande")
                .setItems(actions, (dialog, which) -> {
                    boolean accepter = (which == 0);
                    confirmerDecision(item, accepter);
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void confirmerDecision(DemandeRecueItem item, boolean accepter) {
        String titre = accepter ? "Confirmer l'acceptation" : "Confirmer le refus";
        String message = accepter
                ? "Accepter cette demande ? Les dates seront bloquées et les demandes concurrentes sur les mêmes dates seront refusées."
                : "Refuser cette demande de location ?";

        new AlertDialog.Builder(this)
                .setTitle(titre)
                .setMessage(message)
                .setPositiveButton("Confirmer", (dialog, which) -> mettreAJourStatutDemande(item.reservationId, accepter))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void mettreAJourStatutDemande(int reservationId, boolean accepter) {
        if (actionEnCours || reservationId <= 0) {
            return;
        }
        actionEnCours = true;
        progressBarDemandes.setVisibility(View.VISIBLE);

        // TODO : appeler l'API REST (via network/) pour passer la réservation à "Acceptée"
        // (RG-04 : blocage des dates + refus automatique des demandes concurrentes) ou "Refusée".
        mainHandler.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            progressBarDemandes.setVisibility(View.GONE);
            actionEnCours = false;
            Toast.makeText(
                    DemandesRecuesActivity.this,
                    accepter ? "Demande acceptée." : "Demande refusée.",
                    Toast.LENGTH_SHORT
            ).show();
            chargerDemandesRecues();
        }, 250);
    }

    private static class DemandeRecueItem {
        final int reservationId;
        final String objet;
        final String locataire;
        final String dates;
        final double prix;
        final String statut;

        DemandeRecueItem(int reservationId, String objet, String locataire, String dates, double prix, String statut) {
            this.reservationId = reservationId;
            this.objet = objet;
            this.locataire = locataire;
            this.dates = dates;
            this.prix = prix;
            this.statut = statut;
        }
    }
}