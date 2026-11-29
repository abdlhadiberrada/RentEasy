package com.example.renteasy.activities;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.example.renteasy.adapters.ObjetAdapter;
import com.example.renteasy.models.ObjetItem;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText etRechercheAccueil;
    private Button btnRechercherAccueil;
    private LinearLayout layoutCategories;
    private Button btnQuickPublier, btnQuickLocations, btnQuickFavoris, btnQuickProfil;
    private ProgressBar progressBarAccueil;
    private ListView listViewObjetsRecents;

    private final List<ObjetItem> objetsRecents = new ArrayList<>();
    private final List<ObjetItem> listeObjetsRecents = new ArrayList<>();
    private ObjetAdapter objetAdapter;
    private final String[] categories = {"Bricolage", "Sport", "Photo", "Électronique", "Maison"};

    // État de session temporaire (à remplacer par la session réelle gérée avec Wissal)
    private boolean estConnecte = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initialiserVues();
        chargerCategories();
        chargerObjetsRecentsMock();
        configurerEvenements();
    }

    private void initialiserVues() {
        etRechercheAccueil = findViewById(R.id.etRechercheAccueil);
        btnRechercherAccueil = findViewById(R.id.btnRechercherAccueil);
        layoutCategories = findViewById(R.id.layoutCategories);
        btnQuickPublier = findViewById(R.id.btnQuickPublier);
        btnQuickLocations = findViewById(R.id.btnQuickLocations);
        btnQuickFavoris = findViewById(R.id.btnQuickFavoris);
        btnQuickProfil = findViewById(R.id.btnQuickProfil);
        progressBarAccueil = findViewById(R.id.progressBarAccueil);
        listViewObjetsRecents = findViewById(R.id.listViewObjetsRecents);
    }

    private void chargerCategories() {
        layoutCategories.removeAllViews();
        for (final String categorie : categories) {
            Button btnCategorie = new Button(this);
            btnCategorie.setText(categorie);
            btnCategorie.setAllCaps(false);
            btnCategorie.setBackgroundTintList(getColorStateList(R.color.surface_white));
            btnCategorie.setTextColor(getColorStateList(R.color.text_primary));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMarginEnd(12);
            btnCategorie.setLayoutParams(params);

            btnCategorie.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ouvrirCatalogue(categorie, "");
                }
            });

            layoutCategories.addView(btnCategorie);
        }
    }

    private void chargerObjetsRecentsMock() {
        progressBarAccueil.setVisibility(View.VISIBLE);
        objetsRecents.clear();

        // Données fictives temporaires en attendant l'API d'Abdelhadi
        listeObjetsRecents.add(new ObjetItem(1, "Console PlayStation 5", "Electronique", 120.0, 4.8, "Marrakech", 4, R.drawable.ps5));
        listeObjetsRecents.add(new ObjetItem(2, "Appareil photo Canon EOS R50", "Photo", 100.0, 4.7, "Casablanca", 3, R.drawable.canon_eos));
        listeObjetsRecents.add(new ObjetItem(3, "Perceuse sans fil Bosch", "Bricolage", 60.0, 4.5, "Rabat", 2, R.drawable.perceuse));
        listeObjetsRecents.add(new ObjetItem(4, "Casque audio Sony WH-1000XM5", "Audio", 80.0, 4.9, "Marrakech", 1, R.drawable.casque));
        List<String> libelles = new ArrayList<>();
        for (ObjetItem item : objetsRecents) {
            libelles.add(item.getTitre() + " — " + (int) item.getPrixParJour() + " MAD/j (" + item.getVille() + ") ★" + item.getNoteMoyenne());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                libelles
        );
        listViewObjetsRecents.setAdapter(adapter);
        progressBarAccueil.setVisibility(View.GONE);
    }

    private void configurerEvenements() {
        btnRechercherAccueil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String motCle = etRechercheAccueil.getText().toString().trim();
                ouvrirCatalogue("", motCle);
            }
        });

        etRechercheAccueil.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    String motCle = etRechercheAccueil.getText().toString().trim();
                    ouvrirCatalogue("", motCle);
                    return true;
                }
                return false;
            }
        });

        listViewObjetsRecents.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                ObjetItem objetClique = objetsRecents.get(position);
                Intent intent = new Intent(MainActivity.this, ObjetDetailActivity.class);
                intent.putExtra("objetId", objetClique.getId());
                startActivity(intent);
            }
        });

        btnQuickPublier.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!verifierConnexionOuRediriger("Publier une annonce")) return;
                startActivity(new Intent(MainActivity.this, AddEditAnnonceActivity.class));
            }
        });

        btnQuickLocations.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!verifierConnexionOuRediriger("Mes locations")) return;
                Intent intent = new Intent(MainActivity.this, MesLocationsActivity.class);
                intent.putExtra("role", "LOCATAIRE");
                startActivity(intent);
            }
        });

        btnQuickFavoris.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!verifierConnexionOuRediriger("Mes favoris")) return;
                startActivity(new Intent(MainActivity.this, FavorisActivity.class));
            }
        });

        btnQuickProfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!verifierConnexionOuRediriger("Mon profil")) return;
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
            }
        });
    }

    private void ouvrirCatalogue(String categorie, String motCle) {
        Intent intent = new Intent(MainActivity.this, CatalogueActivity.class);
        if (!TextUtils.isEmpty(categorie)) {
            intent.putExtra("categorie", categorie);
        }
        if (!TextUtils.isEmpty(motCle)) {
            intent.putExtra("mot_cle", motCle);
        }
        startActivity(intent);
    }

    private boolean verifierConnexionOuRediriger(String actionLibelle) {
        if (!estConnecte) {
            Toast.makeText(this, "Connexion requise pour : " + actionLibelle, Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            return false;
        }
        return true;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_profil) {
            if (verifierConnexionOuRediriger("Profil")) {
                startActivity(new Intent(this, ProfileActivity.class));
            }
            return true;
        } else if (id == R.id.action_favoris) {
            if (verifierConnexionOuRediriger("Favoris")) {
                startActivity(new Intent(this, FavorisActivity.class));
            }
            return true;
        } else if (id == R.id.action_mes_annonces) {
            if (verifierConnexionOuRediriger("Mes annonces")) {
                startActivity(new Intent(this, MesAnnoncesActivity.class));
            }
            return true;
        } else if (id == R.id.action_mes_locations) {
            if (verifierConnexionOuRediriger("Mes locations")) {
                Intent intent = new Intent(this, MesLocationsActivity.class);
                intent.putExtra("role", "LOCATAIRE");
                startActivity(intent);
            }
            return true;
        } else if (id == R.id.action_demandes_recues) {
            if (verifierConnexionOuRediriger("Demandes reçues")) {
                startActivity(new Intent(this, DemandesRecuesActivity.class));
            }
            return true;
        } else if (id == R.id.action_connexion_deconnexion) {
            if (!estConnecte) {
                startActivity(new Intent(this, LoginActivity.class));
            } else {
                afficherConfirmationDeconnexion();
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void afficherConfirmationDeconnexion() {
        new AlertDialog.Builder(this)
                .setTitle("Déconnexion")
                .setMessage("Voulez-vous vraiment vous déconnecter ?")
                .setPositiveButton("Oui", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        estConnecte = false;
                        Toast.makeText(MainActivity.this, "Vous êtes déconnecté.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}