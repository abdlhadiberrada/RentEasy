package com.example.renteasy.activities;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.example.renteasy.R;
import com.example.renteasy.database.DatabaseHelper;
import com.example.renteasy.models.Annonce;
import com.example.renteasy.utils.ImageStorageHelper;
import com.example.renteasy.utils.NavigationHelper;

import java.io.File;
import java.io.IOException;

public class AddEditAnnonceActivity extends AppCompatActivity {

    private TextView tvHeader, tvPhotoLabel;
    private ImageView ivPreviewPhoto;
    private EditText etTitre, etPrixJour, etCaution, etVille, etDescription;
    private Spinner spinnerCategorie, spinnerEtat;
    private Button btnPublier;

    private String mode = "CREATE";
    private int objetId = -1;
    private Uri selectedImageUri = null;
    private Uri tempCameraUri = null;

    private final ActivityResultLauncher<String[]> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                        );
                    } catch (SecurityException ignored) {
                    }
                    selectedImageUri = uri;
                    afficherApercuPhoto(uri, "Photo sélectionnée depuis la galerie");
                }
            });

    private final ActivityResultLauncher<Uri> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && tempCameraUri != null) {
                    selectedImageUri = tempCameraUri;
                    afficherApercuPhoto(tempCameraUri, "Photo prise avec la caméra");
                }
            });

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    lancerCamera();
                } else {
                    Toast.makeText(this, "Permission caméra refusée", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_annonce);

        initViews();
        setupSpinners();
        handleIntentData();
        setupListeners();
    }

    private void initViews() {
        ImageButton btnBack = findViewById(R.id.btnBackAddEdit);
        btnBack.setOnClickListener(v -> finish());

        tvHeader = findViewById(R.id.tvHeaderAddEdit);
        tvPhotoLabel = findViewById(R.id.tvPhotoLabel);
        ivPreviewPhoto = findViewById(R.id.ivPreviewPhoto);
        etTitre = findViewById(R.id.etTitreObjet);
        etPrixJour = findViewById(R.id.etPrixJour);
        etCaution = findViewById(R.id.etCaution);
        etVille = findViewById(R.id.etVille);
        etDescription = findViewById(R.id.etDescription);
        spinnerCategorie = findViewById(R.id.spinnerCategorie);
        spinnerEtat = findViewById(R.id.spinnerEtat);
        btnPublier = findViewById(R.id.btnPublierAnnonce);
    }

    private void setupSpinners() {
        String[] categories = {
                "Sélectionner une catégorie",
                "Électronique",
                "Outils",
                "Sport",
                "Maison",
                "Gaming",
                "Photo",
                "Événementiel"
        };
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategorie.setAdapter(catAdapter);

        String[] etats = {"Comme neuf", "Excellent état", "Bon état", "État correct"};
        ArrayAdapter<String> etatAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, etats);
        spinnerEtat.setAdapter(etatAdapter);
    }

    private void handleIntentData() {
        if (getIntent() != null) {
            mode = getIntent().getStringExtra("MODE");
            if ("EDIT".equals(mode)) {
                tvHeader.setText("Modifier l'annonce");
                btnPublier.setText("Enregistrer les modifications");
                objetId = getIntent().getIntExtra("objetId", -1);
                Annonce annonceToEdit = DatabaseHelper.getInstance(this).getAnnonceById(objetId);
                if (annonceToEdit != null) {
                    etTitre.setText(annonceToEdit.getTitre());
                    etPrixJour.setText(String.valueOf((int) annonceToEdit.getPrixParJour()));
                    etCaution.setText(String.valueOf((int) annonceToEdit.getCaution()));
                    etVille.setText(annonceToEdit.getVille());
                    etDescription.setText(annonceToEdit.getDescription());
                    setSpinnerSelection(spinnerCategorie, annonceToEdit.getCategorie());
                    setSpinnerSelection(spinnerEtat, annonceToEdit.getEtat());

                    if (annonceToEdit.getPhotoUrl() != null && !annonceToEdit.getPhotoUrl().isEmpty()) {
                        selectedImageUri = Uri.parse(annonceToEdit.getPhotoUrl());
                        afficherApercuPhoto(selectedImageUri, "Modifier la photo");
                    }
                }
            }
        }
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void setupListeners() {
        LinearLayout boxAjouterPhoto = findViewById(R.id.boxAjouterPhoto);
        boxAjouterPhoto.setOnClickListener(v -> showPhotoSourceDialog());
        btnPublier.setOnClickListener(v -> validateAndSubmit());
    }

    private void showPhotoSourceDialog() {
        String[] options = {"Prendre une photo (Caméra)", "Choisir depuis la galerie"};
        new AlertDialog.Builder(this)
                .setTitle("Ajouter une photo")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        verifierPermissionEtLancerCamera();
                    } else {
                        galleryLauncher.launch(new String[]{"image/*"});
                    }
                })
                .show();
    }

    private void verifierPermissionEtLancerCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            lancerCamera();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void lancerCamera() {
        try {
            File imagesDir = new File(getCacheDir(), "images");
            if (!imagesDir.exists()) {
                imagesDir.mkdirs();
            }
            File photoFile = File.createTempFile("annonce_" + System.currentTimeMillis(), ".jpg", imagesDir);
            tempCameraUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    photoFile
            );
            cameraLauncher.launch(tempCameraUri);
        } catch (IOException e) {
            Toast.makeText(this, "Erreur lors de l'ouverture de la caméra", Toast.LENGTH_SHORT).show();
        }
    }

    private void afficherApercuPhoto(Uri uri, String label) {
        ivPreviewPhoto.getLayoutParams().width = (int) (72 * getResources().getDisplayMetrics().density);
        ivPreviewPhoto.getLayoutParams().height = (int) (72 * getResources().getDisplayMetrics().density);
        ivPreviewPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
        ivPreviewPhoto.setColorFilter(null);
        ivPreviewPhoto.setImageURI(null);
        ivPreviewPhoto.setImageURI(uri);
        tvPhotoLabel.setText(label);
    }

    private void validateAndSubmit() {
        int currentUserId = getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                .getInt("userId", -1);
        if (currentUserId <= 0) {
            Toast.makeText(this, "Veuillez vous connecter pour publier une annonce.", Toast.LENGTH_SHORT).show();
            NavigationHelper.fromMainToLogin(this);
            return;
        }

        String titre = etTitre.getText().toString().trim();
        String categorie = spinnerCategorie.getSelectedItem().toString();
        String prixStr = etPrixJour.getText().toString().trim();
        String cautionStr = etCaution.getText().toString().trim();
        String etat = spinnerEtat.getSelectedItem().toString();
        String ville = etVille.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (TextUtils.isEmpty(titre)) {
            etTitre.setError("Le titre est obligatoire");
            return;
        }
        if (spinnerCategorie.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Veuillez sélectionner une catégorie", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(prixStr)) {
            etPrixJour.setError("Le prix par jour est obligatoire");
            return;
        }
        if (TextUtils.isEmpty(ville)) {
            etVille.setError("La ville est obligatoire");
            return;
        }
        if (TextUtils.isEmpty(description)) {
            etDescription.setError("La description est obligatoire");
            return;
        }

        double prix = Double.parseDouble(prixStr);
        double caution = TextUtils.isEmpty(cautionStr) ? 0 : Double.parseDouble(cautionStr);
        String savedPhotoPath = ImageStorageHelper.saveImagePermanently(this, selectedImageUri, "obj");

        DatabaseHelper db = DatabaseHelper.getInstance(this);
        if ("EDIT".equals(mode) && objetId != -1) {
            db.updateAnnonce(objetId, titre, description, categorie, etat, prix, caution, ville, savedPhotoPath);
            Toast.makeText(this, "Annonce mise à jour !", Toast.LENGTH_SHORT).show();
        } else {
            db.addAnnonce(currentUserId, titre, description, categorie, etat, prix, caution, ville, savedPhotoPath);
            Toast.makeText(this, "Annonce publiée !", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}