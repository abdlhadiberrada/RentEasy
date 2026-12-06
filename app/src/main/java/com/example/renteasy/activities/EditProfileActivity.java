package com.example.renteasy.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.renteasy.R;
import com.example.renteasy.database.DatabaseHelper;
import com.example.renteasy.utils.ImageStorageHelper;
import com.example.renteasy.utils.NavigationHelper;

public class EditProfileActivity extends AppCompatActivity {

    private ImageView imgEditPhoto;
    private EditText edtEditName, edtEditPhone, edtEditCity;
    private Uri selectedAvatarUri = null;

    private final ActivityResultLauncher<String[]> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                        );
                    } catch (SecurityException ignored) {
                    }
                    selectedAvatarUri = uri;
                    if (imgEditPhoto != null) imgEditPhoto.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        TextView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        imgEditPhoto = findViewById(R.id.imgEditPhoto);
        TextView btnChangePhoto = findViewById(R.id.btnChangePhoto);
        edtEditName = findViewById(R.id.edtEditName);
        edtEditPhone = findViewById(R.id.edtEditPhone);
        edtEditCity = findViewById(R.id.edtEditCity);
        Button btnSaveProfile = findViewById(R.id.btnSaveProfile);

        int userId = getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                .getInt("userId", -1);

        DatabaseHelper.UserRecord user = DatabaseHelper.getInstance(this).getUserById(userId);
        if (user != null) {
            if (edtEditName != null) edtEditName.setText(user.nom);
            if (edtEditPhone != null) edtEditPhone.setText(user.telephone);
            if (edtEditCity != null) edtEditCity.setText(user.ville);
            if (imgEditPhoto != null && user.photoUrl != null && !user.photoUrl.isEmpty()) {
                imgEditPhoto.setImageURI(Uri.parse(user.photoUrl));
            }
        }

        if (imgEditPhoto != null) {
            imgEditPhoto.setOnClickListener(v -> galleryLauncher.launch(new String[]{"image/*"}));
        }
        if (btnChangePhoto != null) {
            btnChangePhoto.setOnClickListener(v -> galleryLauncher.launch(new String[]{"image/*"}));
        }

        if (btnSaveProfile != null) {
            btnSaveProfile.setOnClickListener(v -> {
                String nom = edtEditName.getText().toString().trim();
                String tel = edtEditPhone.getText().toString().trim();
                String ville = edtEditCity.getText().toString().trim();

                if (nom.isEmpty() || tel.isEmpty() || ville.isEmpty()) {
                    Toast.makeText(this, "Tous les champs sont obligatoires", Toast.LENGTH_SHORT).show();
                    return;
                }

                String savedPhoto = selectedAvatarUri != null
                        ? ImageStorageHelper.saveImagePermanently(this, selectedAvatarUri, "avatar")
                        : "";

                DatabaseHelper.getInstance(this).updateUserProfile(userId, nom, tel, ville, savedPhoto);

                getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                        .edit()
                        .putString("userName", nom)
                        .putString("userPhone", tel)
                        .putString("userCity", ville)
                        .apply();

                Toast.makeText(this, "Profil mis à jour !", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }
}