package com.example.renteasy.activities;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.example.renteasy.database.DatabaseHelper;
import com.example.renteasy.models.Annonce;
import com.example.renteasy.utils.NavigationHelper;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private LinearLayout containerObjetsPopulaires;
    private EditText etSearchMain;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        containerObjetsPopulaires = findViewById(R.id.containerObjetsPopulaires);
        etSearchMain = findViewById(R.id.etSearchMain);

        setupHeaderAndSearch();
        setupCategories();
        setupQuickActionsAndBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateHeaderUser();
        afficherObjetsPopulaires();
    }

    private void updateHeaderUser() {
        TextView btnHeaderLogin = findViewById(R.id.btnHeaderLogin);
        if (NavigationHelper.isUserLoggedIn(this)) {
            String name = getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                    .getString("userName", "Mon compte");
            btnHeaderLogin.setText(name);
        } else {
            btnHeaderLogin.setText("Se connecter");
        }
    }

    private void setupHeaderAndSearch() {
        TextView btnHeaderLogin = findViewById(R.id.btnHeaderLogin);
        btnHeaderLogin.setOnClickListener(v -> {
            if (NavigationHelper.isUserLoggedIn(this)) {
                NavigationHelper.openMyProfile(this);
            } else {
                NavigationHelper.fromMainToLogin(this);
            }
        });

        findViewById(R.id.btnSearchMain).setOnClickListener(v -> lancerRecherche());
        etSearchMain.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                lancerRecherche();
                return true;
            }
            return false;
        });

        findViewById(R.id.btnDecouvrir).setOnClickListener(v ->
                NavigationHelper.fromMainToCatalogue(this, null, null));
        findViewById(R.id.tvVoirToutObjets).setOnClickListener(v ->
                NavigationHelper.fromMainToCatalogue(this, null, null));
    }

    private void lancerRecherche() {
        String motCle = etSearchMain.getText().toString().trim();
        NavigationHelper.fromMainToCatalogue(this, null, motCle);
    }

    private void setupCategories() {
        findViewById(R.id.catElectronique).setOnClickListener(v ->
                NavigationHelper.fromMainToCatalogue(this, "Électronique", null));
        findViewById(R.id.catOutils).setOnClickListener(v ->
                NavigationHelper.fromMainToCatalogue(this, "Outils", null));
        findViewById(R.id.catSport).setOnClickListener(v ->
                NavigationHelper.fromMainToCatalogue(this, "Sport", null));
        findViewById(R.id.catGaming).setOnClickListener(v ->
                NavigationHelper.fromMainToCatalogue(this, "Gaming", null));

        findViewById(R.id.tvVoirToutCategories).setOnClickListener(v -> afficherToutesLesCategories());
    }

    private void afficherToutesLesCategories() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_categories, null);
        dialog.setContentView(sheetView);

        if (dialog.getWindow() != null) {
            dialog.getWindow().findViewById(com.google.android.material.R.id.design_bottom_sheet)
                    .setBackgroundResource(android.R.color.transparent);
        }

        View.OnClickListener listener = v -> {
            dialog.dismiss();
            String cat = null;
            int id = v.getId();
            if (id == R.id.bsCatElectronique) cat = "Électronique";
            else if (id == R.id.bsCatOutils) cat = "Outils";
            else if (id == R.id.bsCatSport) cat = "Sport";
            else if (id == R.id.bsCatGaming) cat = "Gaming";
            else if (id == R.id.bsCatMaison) cat = "Maison";
            else if (id == R.id.bsCatEvenementiel) cat = "Événementiel";
            NavigationHelper.fromMainToCatalogue(this, cat, null);
        };

        sheetView.findViewById(R.id.bsCatElectronique).setOnClickListener(listener);
        sheetView.findViewById(R.id.bsCatOutils).setOnClickListener(listener);
        sheetView.findViewById(R.id.bsCatSport).setOnClickListener(listener);
        sheetView.findViewById(R.id.bsCatGaming).setOnClickListener(listener);
        sheetView.findViewById(R.id.bsCatMaison).setOnClickListener(listener);
        sheetView.findViewById(R.id.bsCatEvenementiel).setOnClickListener(listener);


        dialog.show();
    }

    private boolean verifierConnexionOuRediriger() {
        if (!NavigationHelper.isUserLoggedIn(this)) {
            Toast.makeText(this, "Veuillez vous connecter d'abord", Toast.LENGTH_SHORT).show();
            NavigationHelper.fromMainToLogin(this);
            return false;
        }
        return true;
    }

    private void setupQuickActionsAndBottomNav() {
        findViewById(R.id.btnQuickMesAnnonces).setOnClickListener(v -> {
            if (verifierConnexionOuRediriger()) NavigationHelper.fromMainToMesAnnonces(this);
        });

        findViewById(R.id.btnQuickDemandesRecues).setOnClickListener(v -> {
            if (verifierConnexionOuRediriger()) NavigationHelper.fromMainToDemandesRecues(this);
        });

        findViewById(R.id.navFavoris).setOnClickListener(v -> {
            if (verifierConnexionOuRediriger()) NavigationHelper.fromMainToFavoris(this);
        });

        findViewById(R.id.navPublier).setOnClickListener(v -> {
            if (verifierConnexionOuRediriger()) NavigationHelper.fromMesAnnoncesToCreate(this);
        });

        findViewById(R.id.navLocations).setOnClickListener(v -> {
            if (verifierConnexionOuRediriger()) NavigationHelper.fromMainToMesLocations(this, "locataire");
        });

        findViewById(R.id.navProfil).setOnClickListener(v -> {
            if (verifierConnexionOuRediriger()) NavigationHelper.openMyProfile(this);
        });
    }

    private void afficherObjetsPopulaires() {
        containerObjetsPopulaires.removeAllViews();
        List<Annonce> annonces = DatabaseHelper.getInstance(this).getAllAnnoncesDisponibles();

        if (annonces.isEmpty()) {
            TextView tvVide = new TextView(this);
            tvVide.setText("Aucun objet publié pour le moment.\nAppuyez sur '+' pour publier votre premier objet !");
            tvVide.setPadding(16, 24, 16, 24);
            containerObjetsPopulaires.addView(tvVide);
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Annonce annonce : annonces) {
            View card = inflater.inflate(R.layout.item_annonce, containerObjetsPopulaires, false);

            TextView tvTitre = card.findViewById(R.id.tvAnnonceTitre);
            TextView tvPrix = card.findViewById(R.id.tvAnnoncePrix);
            TextView tvStatut = card.findViewById(R.id.tvAnnonceStatut);
            TextView tvCategorie = card.findViewById(R.id.tvAnnonceCategorie);
            ImageView ivPhoto = card.findViewById(R.id.ivAnnoncePhoto);
            View btnMore = card.findViewById(R.id.btnAnnonceMore);

            tvTitre.setText(annonce.getTitre());
            tvPrix.setText(String.format("%.0f MAD/jour", annonce.getPrixParJour()));
            tvStatut.setText(annonce.getStatut());
            tvCategorie.setText(annonce.getCategorie());
            btnMore.setVisibility(View.GONE);

            if (annonce.getPhotoUrl() != null && !annonce.getPhotoUrl().isEmpty()) {
                ivPhoto.setImageURI(Uri.parse(annonce.getPhotoUrl()));
            }

            card.setOnClickListener(v ->
                    NavigationHelper.toObjetDetail(this, annonce.getId()));

            containerObjetsPopulaires.addView(card);
        }
    }
}