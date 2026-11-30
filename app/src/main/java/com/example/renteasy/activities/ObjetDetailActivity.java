package com.example.renteasy.activities;

import android.net.Uri;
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
import com.example.renteasy.models.Annonce;
import com.example.renteasy.utils.LocalDataStore;
import com.example.renteasy.utils.NavigationHelper;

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

    private int objetId = 1;
    private int proprietaireId = 10;
    private boolean estFavori = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_objet_detail);

        recupererExtras();
        initialiserVues();
        chargerDetails();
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

    private void chargerDetails() {
        progressBarDetail.setVisibility(View.VISIBLE);

        Annonce annonce = LocalDataStore.getInstance().getAnnonceById(objetId);

        if (annonce != null) {
            tvDetailTitre.setText(annonce.getTitre());
            tvDetailPrix.setText(String.format("%.0f MAD / jour", annonce.getPrixParJour()));
            tvDetailEtat.setText("État : " + annonce.getEtat());
            tvDetailVille.setText("Ville : " + annonce.getVille());
            tvDetailCaution.setText(String.format("Caution : %.0f MAD", annonce.getCaution()));
            tvDetailDescription.setText(annonce.getDescription());

            if (annonce.getPhotoUrl() != null && !annonce.getPhotoUrl().isEmpty()) {
                imgDetailObjet.setImageURI(Uri.parse(annonce.getPhotoUrl()));
            } else {
                chargerImageParDefaut();
            }
        } else {
            tvDetailTitre.setText("Console PlayStation 5 (ID #" + objetId + ")");
            tvDetailPrix.setText("120 MAD / jour");
            tvDetailEtat.setText("État : Très bon état");
            tvDetailVille.setText("Ville : Marrakech");
            tvDetailCaution.setText("Caution : 1000 MAD");
            tvDetailDescription.setText("Console PS5 en excellent état, fournie avec 2 manettes et câbles d'alimentation/HDMI.");
            chargerImageParDefaut();
        }

        ratingDetailObjet.setRating(4.8f);
        tvDetailNoteTexte.setText("4.8 (12 avis)");

        proprietaireId = 10;
        tvDetailProprietaireNom.setText("Abde El Hadi");
        tvDetailProprietaireNote.setText("Note : ★ 4.9 - Voir le profil");

        tvDetailDisponibilites.setText("Jours libres disponibles - Indisponible du 10/12 au 12/12 (réservé/bloqué)");
        tvDetailApercuAvis.setText("\"Matériel impeccable et remise ponctuelle.\" - Yassine (5/5)");

        mettreAJourIconeFavori();
        progressBarDetail.setVisibility(View.GONE);
    }

    private void chargerImageParDefaut() {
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
            if (!NavigationHelper.isUserLoggedIn(this)) {
                Toast.makeText(this, "Connexion requise : Ajouter aux favoris", Toast.LENGTH_SHORT).show();
                NavigationHelper.fromMainToLogin(this);
                return;
            }
            estFavori = !estFavori;
            mettreAJourIconeFavori();
            Toast.makeText(
                    this,
                    estFavori ? "Ajouté aux favoris" : "Retiré des favoris",
                    Toast.LENGTH_SHORT
            ).show();
        });

        View.OnClickListener clicProprietaire = v ->
                NavigationHelper.fromObjetDetailToProfile(this, proprietaireId);
        tvDetailProprietaireNom.setOnClickListener(clicProprietaire);
        tvDetailProprietaireNote.setOnClickListener(clicProprietaire);

        tvDetailApercuAvis.setOnClickListener(v ->
                NavigationHelper.fromProfileToAvisList(this, proprietaireId));

        btnDetailContacter.setOnClickListener(v ->
                Toast.makeText(this, "Contact avec le propriétaire", Toast.LENGTH_SHORT).show()
        );

        btnDetailReserver.setOnClickListener(v ->
                NavigationHelper.fromObjetDetailToReservation(this, objetId));
    }
}