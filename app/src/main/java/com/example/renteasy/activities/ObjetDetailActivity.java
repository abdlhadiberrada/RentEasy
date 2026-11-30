package com.example.renteasy.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;

public class ObjetDetailActivity extends AppCompatActivity {

    private ProgressBar progressBarDetail;
    private ImageView imgDetailObjet;
    private ImageButton btnDetailFavori;
    private TextView tvDetailTitre;
    private RatingBar ratingDetailObjet;
    private TextView tvDetailNoteTexte;
    private TextView tvDetailPrix;
    private TextView tvDetailEtat;
    private TextView tvDetailVille;
    private TextView tvDetailCaution;
    private TextView tvDetailDescription;
    private TextView tvDetailProprietaireNom;
    private TextView tvDetailProprietaireNote;
    private Button btnDetailContacter;
    private TextView tvDetailDisponibilites;
    private TextView tvDetailApercuAvis;
    private Button btnDetailReserver;

    private int objetId = -1;
    private int proprietaireId = 10;
    private boolean estFavori = false;
    private boolean estConnecte = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_objet_detail);

        recupererExtras();
        initialiserVues();
        chargerDetailsMock();
        configurerEvenements();
    }

    private void recupererExtras() {
        if (getIntent() != null) {
            objetId = getIntent().getIntExtra("objetId", 1);
        }
    }

    private void initialiserVues() {
        progressBarDetail = findViewById(R.id.progressBarDetail);
        imgDetailObjet = findViewById(R.id.imgDetailObjet);
        btnDetailFavori = findViewById(R.id.btnDetailFavori);
        tvDetailTitre = findViewById(R.id.tvDetailTitre);
        ratingDetailObjet = findViewById(R.id.ratingDetailObjet);
        tvDetailNoteTexte = findViewById(R.id.tvDetailNoteTexte);
        tvDetailPrix = findViewById(R.id.tvDetailPrix);
        tvDetailEtat = findViewById(R.id.tvDetailEtat);
        tvDetailVille = findViewById(R.id.tvDetailVille);
        tvDetailCaution = findViewById(R.id.tvDetailCaution);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        tvDetailProprietaireNom = findViewById(R.id.tvDetailProprietaireNom);
        tvDetailProprietaireNote = findViewById(R.id.tvDetailProprietaireNote);
        btnDetailContacter = findViewById(R.id.btnDetailContacter);
        tvDetailDisponibilites = findViewById(R.id.tvDetailDisponibilites);
        tvDetailApercuAvis = findViewById(R.id.tvDetailApercuAvis);
        btnDetailReserver = findViewById(R.id.btnDetailReserver);
    }

    private void chargerDetailsMock() {
        progressBarDetail.setVisibility(View.VISIBLE);

        tvDetailTitre.setText("Console PlayStation 5 (ID #" + objetId + ")");
        ratingDetailObjet.setRating(4.8f);
        tvDetailNoteTexte.setText("4.8 (12 avis)");
        tvDetailPrix.setText("120 MAD / jour");
        tvDetailEtat.setText("Etat : Tres bon etat");
        tvDetailVille.setText("Ville : Marrakech");
        tvDetailCaution.setText("Caution : 1000 MAD");
        tvDetailDescription.setText("Console PS5 en excellent etat, fournie avec 2 manettes et cables d'alimentation/HDMI.");

        proprietaireId = 10;
        tvDetailProprietaireNom.setText("Abde El Hadi");
        tvDetailProprietaireNote.setText("Note : * 4.9 - Voir le profil");

        tvDetailDisponibilites.setText("Jours libres disponibles - Indisponible du 10/12 au 12/12 (reserve/bloque)");
        tvDetailApercuAvis.setText("\"Materiel impeccable et remise ponctuelle.\" - Yassine (5/5)");

        mettreAJourIconeFavori();
        progressBarDetail.setVisibility(View.GONE);

        int imageRes;
        switch (objetId) {
            case 2:
                imageRes = R.drawable.canon_eos;
                break;
            case 3:
                imageRes = R.drawable.perceuse;
                break;
            case 4:
                imageRes = R.drawable.casque;
                break;
            default:
                imageRes = R.drawable.ps5;
                break;
        }
        imgDetailObjet.setImageResource(imageRes);
    }

    private void mettreAJourIconeFavori() {
        if (estFavori) {
            btnDetailFavori.setImageResource(android.R.drawable.btn_star_big_on);
        } else {
            btnDetailFavori.setImageResource(android.R.drawable.btn_star_big_off);
        }
    }

    private void configurerEvenements() {
        btnDetailFavori.setOnClickListener(v -> {
            if (!verifierConnexionOuRediriger("Ajouter aux favoris")) return;
            estFavori = !estFavori;
            mettreAJourIconeFavori();
            Toast.makeText(
                    this,
                    estFavori ? "Ajoute aux favoris" : "Retire des favoris",
                    Toast.LENGTH_SHORT
            ).show();
        });

        View.OnClickListener clicProprietaire = v -> ouvrirEcranAvecId(
                "com.example.renteasy.activities.ProfileActivity",
                "userId",
                proprietaireId
        );
        tvDetailProprietaireNom.setOnClickListener(clicProprietaire);
        tvDetailProprietaireNote.setOnClickListener(clicProprietaire);

        btnDetailContacter.setOnClickListener(v ->
                Toast.makeText(this, "Contact avec le proprietaire", Toast.LENGTH_SHORT).show()
        );

        btnDetailReserver.setOnClickListener(v -> {
            if (!verifierConnexionOuRediriger("Reserver cet objet")) return;
            ouvrirEcranAvecId(
                    "com.example.renteasy.activities.ReservationActivity",
                    "objetId",
                    objetId
            );
        });
    }

    private boolean verifierConnexionOuRediriger(String action) {
        if (!estConnecte) {
            Toast.makeText(this, "Connexion requise : " + action, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent();
            intent.setClassName(this, "com.example.renteasy.activities.LoginActivity");
            intent.putExtra("retourObjetId", objetId);
            lancerIntentEnSecurite(intent, "LoginActivity");
            return false;
        }
        return true;
    }

    private void ouvrirEcranAvecId(String className, String extraKey, int extraValue) {
        Intent intent = new Intent();
        intent.setClassName(this, className);
        intent.putExtra(extraKey, extraValue);
        String simpleName = className.substring(className.lastIndexOf('.') + 1);
        lancerIntentEnSecurite(intent, simpleName);
    }

    private void lancerIntentEnSecurite(Intent intent, String nomEcran) {
        try {
            Class.forName(intent.getComponent().getClassName());
            startActivity(intent);
        } catch (ClassNotFoundException e) {
            Toast.makeText(this, "Ecran pas encore cree : " + nomEcran, Toast.LENGTH_SHORT).show();
        }
    }
}