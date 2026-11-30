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

import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.example.renteasy.models.Annonce;
import com.example.renteasy.utils.LocalDataStore;
import com.example.renteasy.utils.NavigationHelper;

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
        afficherObjetsPopulaires();
    }

    private void setupHeaderAndSearch() {
        TextView btnHeaderLogin = findViewById(R.id.btnHeaderLogin);
        if (NavigationHelper.isUserLoggedIn(this)) {
            btnHeaderLogin.setText("Abde El Hadi");
        }
        btnHeaderLogin.setOnClickListener(v -> NavigationHelper.fromMainToLogin(this));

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
        findViewById(R.id.tvVoirToutCategories).setOnClickListener(v ->
                NavigationHelper.fromMainToCatalogue(this, null, null));
    }

    private void setupQuickActionsAndBottomNav() {
        findViewById(R.id.btnQuickMesAnnonces).setOnClickListener(v ->
                NavigationHelper.fromMainToMesAnnonces(this));

        findViewById(R.id.btnQuickDemandesRecues).setOnClickListener(v ->
                NavigationHelper.fromMainToDemandesRecues(this));

        findViewById(R.id.navFavoris).setOnClickListener(v ->
                NavigationHelper.fromMainToFavoris(this));

        findViewById(R.id.navPublier).setOnClickListener(v ->
                NavigationHelper.fromMesAnnoncesToCreate(this));

        findViewById(R.id.navLocations).setOnClickListener(v ->
                NavigationHelper.fromMainToMesLocations(this, "locataire"));

        findViewById(R.id.navProfil).setOnClickListener(v ->
                NavigationHelper.openMyProfile(this));
    }

    private void afficherObjetsPopulaires() {
        containerObjetsPopulaires.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (Annonce annonce : LocalDataStore.getInstance().getAnnonces()) {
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