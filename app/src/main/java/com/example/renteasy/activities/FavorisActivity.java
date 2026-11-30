package com.example.renteasy.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.example.renteasy.adapters.FavoriAdapter;
import com.example.renteasy.models.ObjetItem;

import java.util.ArrayList;
import java.util.List;

public class FavorisActivity extends AppCompatActivity {

    private TextView tvCompteurFavoris;
    private ProgressBar progressBarFavoris;
    private LinearLayout layoutFavorisVide;
    private Button btnExplorerCatalogueFavoris;
    private ListView listViewFavoris;

    private final List<ObjetItem> listeFavoris = new ArrayList<>();
    private FavoriAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favoris);

        initialiserVues();
        chargerFavorisMock();
        configurerEvenements();
    }

    private void initialiserVues() {
        tvCompteurFavoris = findViewById(R.id.tvCompteurFavoris);
        progressBarFavoris = findViewById(R.id.progressBarFavoris);
        layoutFavorisVide = findViewById(R.id.layoutFavorisVide);
        btnExplorerCatalogueFavoris = findViewById(R.id.btnExplorerCatalogueFavoris);
        listViewFavoris = findViewById(R.id.listViewFavoris);

        adapter = new FavoriAdapter(this, listeFavoris, (position, favori) ->
                afficherConfirmationRetrait(position, favori)
        );
        listViewFavoris.setAdapter(adapter);
    }

    private void chargerFavorisMock() {
        progressBarFavoris.setVisibility(View.VISIBLE);
        listeFavoris.clear();

        listeFavoris.add(new ObjetItem(1, "Console PlayStation 5", "Electronique", 120.0, 4.8, "Marrakech", 4, 0));
        listeFavoris.add(new ObjetItem(2, "Appareil photo Canon EOS R50", "Photo", 100.0, 4.7, "Casablanca", 3, 0));

        adapter.notifyDataSetChanged();
        progressBarFavoris.setVisibility(View.GONE);
        mettreAJourAffichage();
    }

    private void configurerEvenements() {
        listViewFavoris.setOnItemClickListener((parent, view, position, id) -> {
            ObjetItem favoriClique = listeFavoris.get(position);
            Intent intent = new Intent();
            intent.setClassName(FavorisActivity.this, "com.example.renteasy.activities.ObjetDetailActivity");
            intent.putExtra("objetId", favoriClique.getId());
            try {
                Class.forName(intent.getComponent().getClassName());
                startActivity(intent);
            } catch (ClassNotFoundException e) {
                Toast.makeText(this, "ObjetDetailActivity pas encore cree (objetId=" + favoriClique.getId() + ")", Toast.LENGTH_SHORT).show();
            }
        });

        listViewFavoris.setOnItemLongClickListener((parent, view, position, id) -> {
            ObjetItem favoriSelectionne = listeFavoris.get(position);
            afficherConfirmationRetrait(position, favoriSelectionne);
            return true;
        });

        btnExplorerCatalogueFavoris.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setClassName(FavorisActivity.this, "com.example.renteasy.activities.CatalogueActivity");
            try {
                Class.forName(intent.getComponent().getClassName());
                startActivity(intent);
            } catch (ClassNotFoundException e) {
                Toast.makeText(this, "CatalogueActivity pas encore cree", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void afficherConfirmationRetrait(int position, ObjetItem favori) {
        new AlertDialog.Builder(this)
                .setTitle("Retirer des favoris")
                .setMessage("Voulez-vous retirer \"" + favori.getTitre() + "\" de vos favoris ?")
                .setPositiveButton("Retirer", (dialog, which) -> {
                    listeFavoris.remove(position);
                    adapter.notifyDataSetChanged();
                    mettreAJourAffichage();
                    Toast.makeText(FavorisActivity.this, "Retire des favoris.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void mettreAJourAffichage() {
        int nb = listeFavoris.size();
        String texteCompteur = nb <= 1 ? nb + " objet enregistré" : nb + " objets enregistrés";
        tvCompteurFavoris.setText(texteCompteur);

        boolean estVide = listeFavoris.isEmpty();
        layoutFavorisVide.setVisibility(estVide ? View.VISIBLE : View.GONE);
        listViewFavoris.setVisibility(estVide ? View.GONE : View.VISIBLE);
    }
}