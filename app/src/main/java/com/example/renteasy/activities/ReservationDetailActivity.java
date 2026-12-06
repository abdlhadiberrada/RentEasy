package com.example.renteasy.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.example.renteasy.database.DatabaseHelper;
import com.example.renteasy.utils.NavigationHelper;

import java.util.Locale;

public class ReservationDetailActivity extends AppCompatActivity {

    private TextView tvDetailObjet;
    private TextView tvDetailDates;
    private TextView tvDetailPrix;
    private TextView tvDetailStatut;
    private TextView tvDetailInterlocuteur;
    private ProgressBar progressBarDetail;
    private Button btnAnnulerReservation;
    private Button btnRemiseObjet;
    private Button btnMarquerTerminee;
    private Button btnLaisserAvis;
    private Button btnContacter;

    private int reservationId = -1;
    private DatabaseHelper.ReservationDetailRecord record;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation_detail);

        initialiserVues();
        if (getIntent() != null) {
            reservationId = getIntent().getIntExtra("reservationId", -1);
        }
        configurerActions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerDetailsDepuisSQLite();
    }

    private void initialiserVues() {
        tvDetailObjet = findViewById(R.id.tvDetailObjet);
        tvDetailDates = findViewById(R.id.tvDetailDates);
        tvDetailPrix = findViewById(R.id.tvDetailPrix);
        tvDetailStatut = findViewById(R.id.tvDetailStatut);
        tvDetailInterlocuteur = findViewById(R.id.tvDetailInterlocuteur);
        progressBarDetail = findViewById(R.id.progressBarDetail);
        btnAnnulerReservation = findViewById(R.id.btnAnnulerReservation);
        btnRemiseObjet = findViewById(R.id.btnRemiseObjet);
        btnMarquerTerminee = findViewById(R.id.btnMarquerTerminee);
        btnLaisserAvis = findViewById(R.id.btnLaisserAvis);
        btnContacter = findViewById(R.id.btnContacter);
    }

    private void chargerDetailsDepuisSQLite() {
        progressBarDetail.setVisibility(View.VISIBLE);
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        record = db.getReservationDetail(reservationId);

        if (record == null) {
            Toast.makeText(this, "Réservation introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        int currentUserId = getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                .getInt("userId", -1);
        boolean estProprietaire = (currentUserId == record.proprietaireId);

        tvDetailObjet.setText("Objet : " + record.objetTitre);
        tvDetailDates.setText("Dates : " + record.dateDebut + " - " + record.dateFin);
        tvDetailPrix.setText(String.format(Locale.FRANCE, "Prix : %.0f MAD", record.prixTotal));
        tvDetailStatut.setText("Statut : " + record.statut);
        tvDetailInterlocuteur.setText(estProprietaire
                ? "Locataire : " + record.locataireNom
                : "Propriétaire : " + record.proprietaireNom);

        progressBarDetail.setVisibility(View.GONE);
        mettreAJourInterfaceSelonStatut(estProprietaire);
    }

    private void mettreAJourInterfaceSelonStatut(boolean estProprietaire) {
        btnAnnulerReservation.setVisibility(View.GONE);
        btnRemiseObjet.setVisibility(View.GONE);
        btnMarquerTerminee.setVisibility(View.GONE);
        btnLaisserAvis.setVisibility(View.GONE);

        DatabaseHelper db = DatabaseHelper.getInstance(this);

        switch (record.statut) {
            case "En attente":
                if (!estProprietaire) {
                    btnAnnulerReservation.setVisibility(View.VISIBLE);
                }
                break;

            case "Acceptée":
                if (estProprietaire) {
                    btnRemiseObjet.setVisibility(View.VISIBLE);
                } else {
                    btnAnnulerReservation.setVisibility(View.VISIBLE);
                }
                break;

            case "En cours":
                if (estProprietaire) {
                    btnMarquerTerminee.setVisibility(View.VISIBLE);
                }
                break;

            case "Terminée":
                if (!estProprietaire && !db.existsAvisForReservation(record.id)) {
                    btnLaisserAvis.setVisibility(View.VISIBLE);
                }
                break;
        }
    }

    private void configurerActions() {
        btnAnnulerReservation.setOnClickListener(v -> changerStatut("Annulée", "Réservation annulée."));
        btnRemiseObjet.setOnClickListener(v -> changerStatut("En cours", "Remise confirmée — location en cours."));
        btnMarquerTerminee.setOnClickListener(v -> changerStatut("Terminée", "Location terminée !"));

        btnLaisserAvis.setOnClickListener(v -> {
            if (record != null) {
                NavigationHelper.fromReservationDetailToAddAvis(
                        this,
                        record.id,
                        record.proprietaireId
                );
            }
        });

        btnContacter.setOnClickListener(v -> {
            if (record == null) return;
            int currentUserId = getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                    .getInt("userId", -1);
            int targetId = (currentUserId == record.proprietaireId)
                    ? record.locataireId
                    : record.proprietaireId;

            DatabaseHelper.UserRecord targetUser = DatabaseHelper.getInstance(this).getUserById(targetId);
            if (targetUser != null && targetUser.telephone != null && !targetUser.telephone.isEmpty()) {
                startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + targetUser.telephone)));
            } else {
                Toast.makeText(this, "Numéro de téléphone indisponible", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void changerStatut(String nouveauStatut, String message) {
        DatabaseHelper.getInstance(this).updateReservationStatut(reservationId, nouveauStatut);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        chargerDetailsDepuisSQLite();
    }
}