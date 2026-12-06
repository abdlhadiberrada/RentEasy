package com.example.renteasy.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.example.renteasy.database.DatabaseHelper;
import com.example.renteasy.models.Annonce;
import com.example.renteasy.models.Avis;
import com.example.renteasy.models.PeriodeIndisponible;
import com.example.renteasy.utils.NavigationHelper;

import java.util.List;
import java.util.Locale;

public class ObjetDetailActivity extends AppCompatActivity {

    private int objetId = -1;
    private Annonce annonce;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_objet_detail);

        objetId = getIntent().getIntExtra("objetId", -1);
        if (objetId <= 0) {
            Toast.makeText(this, "Objet introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        chargerDetailsDepuisSQLite();
    }

    private void chargerDetailsDepuisSQLite() {
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        annonce = db.getAnnonceById(objetId);
        if (annonce == null) {
            Toast.makeText(this, "Annonce supprimée ou introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        DatabaseHelper.UserRecord proprietaire = db.getUserById(annonce.getProprietaireId());
        String propNom = proprietaire != null ? proprietaire.nom : "Propriétaire #" + annonce.getProprietaireId();
        String propTel = proprietaire != null ? proprietaire.telephone : "";
        double noteMoyenne = db.getAverageRatingForOwner(annonce.getProprietaireId());
        List<Avis> avisList = db.getAvisForOwner(annonce.getProprietaireId());

        ImageView imgDetailObjet = findViewById(R.id.imgDetailObjet);
        ImageButton btnDetailFavori = findViewById(R.id.btnDetailFavori);
        TextView tvDetailTitre = findViewById(R.id.tvDetailTitre);
        RatingBar ratingDetailObjet = findViewById(R.id.ratingDetailObjet);
        TextView tvDetailNoteTexte = findViewById(R.id.tvDetailNoteTexte);
        TextView tvDetailPrix = findViewById(R.id.tvDetailPrix);
        TextView tvDetailEtat = findViewById(R.id.tvDetailEtat);
        TextView tvDetailVille = findViewById(R.id.tvDetailVille);
        TextView tvDetailCaution = findViewById(R.id.tvDetailCaution);
        TextView tvDetailDescription = findViewById(R.id.tvDetailDescription);
        TextView tvDetailProprietaireNom = findViewById(R.id.tvDetailProprietaireNom);
        TextView tvDetailProprietaireNote = findViewById(R.id.tvDetailProprietaireNote);
        Button btnDetailContacter = findViewById(R.id.btnDetailContacter);
        TextView tvDetailDisponibilites = findViewById(R.id.tvDetailDisponibilites);
        TextView tvDetailApercuAvis = findViewById(R.id.tvDetailApercuAvis);
        Button btnDetailReserver = findViewById(R.id.btnDetailReserver);

        if (imgDetailObjet != null && annonce.getPhotoUrl() != null && !annonce.getPhotoUrl().isEmpty()) {
            imgDetailObjet.setImageURI(Uri.parse(annonce.getPhotoUrl()));
        }
        if (tvDetailTitre != null) tvDetailTitre.setText(annonce.getTitre());
        if (ratingDetailObjet != null) ratingDetailObjet.setRating((float) noteMoyenne);
        if (tvDetailNoteTexte != null) {
            tvDetailNoteTexte.setText(String.format(Locale.FRANCE, "%.1f (%d avis)", noteMoyenne, avisList.size()));
        }
        if (tvDetailPrix != null) {
            tvDetailPrix.setText(String.format(Locale.FRANCE, "%.0f MAD / jour", annonce.getPrixParJour()));
        }
        if (tvDetailEtat != null) tvDetailEtat.setText("État : " + annonce.getEtat());
        if (tvDetailVille != null) tvDetailVille.setText("Ville : " + annonce.getVille());
        if (tvDetailCaution != null) {
            tvDetailCaution.setText(String.format(Locale.FRANCE, "Caution : %.0f MAD", annonce.getCaution()));
        }
        if (tvDetailDescription != null) tvDetailDescription.setText(annonce.getDescription());

        if (tvDetailProprietaireNom != null) tvDetailProprietaireNom.setText(propNom);
        if (tvDetailProprietaireNote != null) {
            tvDetailProprietaireNote.setText(String.format(Locale.FRANCE, "Note : ★ %.1f • Voir le profil", noteMoyenne));
            tvDetailProprietaireNote.setOnClickListener(v ->
                    NavigationHelper.fromObjetDetailToProfile(this, annonce.getProprietaireId()));
        }

        if (btnDetailContacter != null) {
            btnDetailContacter.setOnClickListener(v -> {
                if (!propTel.isEmpty()) {
                    Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + propTel));
                    startActivity(dial);
                } else {
                    Toast.makeText(this, "Numéro indisponible", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // Périodes indisponibles depuis SQLite
        if (tvDetailDisponibilites != null) {
            List<PeriodeIndisponible> periodes = db.getPeriodesForObjet(objetId);
            if (periodes.isEmpty()) {
                tvDetailDisponibilites.setText("Disponible — Aucune date réservée pour le moment.");
            } else {
                StringBuilder sb = new StringBuilder("Dates indisponibles :\n");
                for (PeriodeIndisponible p : periodes) {
                    sb.append("• Du ").append(p.getDateDebut())
                            .append(" au ").append(p.getDateFin())
                            .append(" (").append(p.getMotif()).append(")\n");
                }
                tvDetailDisponibilites.setText(sb.toString().trim());
            }
        }

        // Aperçu des avis récents depuis SQLite
        if (tvDetailApercuAvis != null) {
            if (avisList.isEmpty()) {
                tvDetailApercuAvis.setText("Aucun avis pour le moment.");
            } else {
                Avis dernier = avisList.get(0);
                tvDetailApercuAvis.setText(String.format(Locale.FRANCE,
                        "★ %.1f — %s : « %s »\n(Appuyez pour voir tous les avis)",
                        dernier.rating, dernier.author, dernier.comment));
            }
            tvDetailApercuAvis.setOnClickListener(v ->
                    NavigationHelper.fromProfileToAvisList(this, annonce.getProprietaireId()));
        }

        final int currentUserId = getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                .getInt("userId", -1);

        // Favoris (RG-06)
        if (btnDetailFavori != null) {
            if (currentUserId > 0 && db.isFavori(currentUserId, objetId)) {
                btnDetailFavori.setImageResource(android.R.drawable.btn_star_big_on);
            }
            btnDetailFavori.setOnClickListener(v -> {
                if (currentUserId <= 0) {
                    Toast.makeText(this, "Connectez-vous pour gérer vos favoris", Toast.LENGTH_SHORT).show();
                    NavigationHelper.fromMainToLogin(this);
                    return;
                }
                boolean added = db.toggleFavori(currentUserId, objetId);
                btnDetailFavori.setImageResource(added
                        ? android.R.drawable.btn_star_big_on
                        : android.R.drawable.btn_star_big_off);
                Toast.makeText(this, added ? "Ajouté aux favoris" : "Retiré des favoris", Toast.LENGTH_SHORT).show();
            });
        }

        // Bouton Réserver (RG-01)
        if (btnDetailReserver != null) {
            if (currentUserId == annonce.getProprietaireId()) {
                btnDetailReserver.setVisibility(View.GONE);
            } else {
                btnDetailReserver.setOnClickListener(v ->
                        NavigationHelper.fromObjetDetailToReservation(this, annonce.getId()));
            }
        }
    }
}