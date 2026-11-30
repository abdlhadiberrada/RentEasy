package com.example.renteasy.activities;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.renteasy.R;
import com.example.renteasy.utils.NavigationHelper;

public class ProfileActivity extends Activity {

    private ImageView imgPhoto;
    private TextView txtProfileName, txtProfileEmail;
    private TextView txtProfilePhone, txtProfileCity;
    private TextView txtRating, btnBack, btnLogout;

    private Button btnReviews, btnEditProfile;
    private int userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        if (getIntent() != null) {
            userId = getIntent().getIntExtra("userId", -1);
        }

        imgPhoto = findViewById(R.id.imgPhoto);
        txtProfileName = findViewById(R.id.txtProfileName);
        txtProfileEmail = findViewById(R.id.txtProfileEmail);
        txtProfilePhone = findViewById(R.id.txtProfilePhone);
        txtProfileCity = findViewById(R.id.txtProfileCity);
        txtRating = findViewById(R.id.txtRating);
        btnBack = findViewById(R.id.btnBack);
        btnLogout = findViewById(R.id.btnLogout);

        btnReviews = findViewById(R.id.btnReviews);
        btnEditProfile = findViewById(R.id.btnEditProfile);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> NavigationHelper.goBack(this));
        }

        if (userId > 0) {
            btnEditProfile.setVisibility(View.GONE);
            if (btnLogout != null) btnLogout.setVisibility(View.GONE);
        }

        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
            intent.putExtra("name", txtProfileName.getText().toString());
            intent.putExtra("phone", txtProfilePhone.getText().toString().replace("Téléphone : ", ""));
            intent.putExtra("city", txtProfileCity.getText().toString().replace("Ville : ", ""));
            startActivity(intent);
        });

        btnReviews.setOnClickListener(v ->
                NavigationHelper.fromProfileToAvisList(ProfileActivity.this, userId > 0 ? userId : 10));

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("Déconnexion")
                    .setMessage("Voulez-vous vraiment vous déconnecter ?")
                    .setPositiveButton("Oui", (dialog, which) -> {
                        getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                                .edit()
                                .putBoolean("isLoggedIn", false)
                                .apply();
                        NavigationHelper.fromMainToLogin(this);
                        finish();
                    })
                    .setNegativeButton("Annuler", null)
                    .show());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (userId > 0) {
            txtProfileName.setText("Abde El Hadi");
            txtProfileEmail.setText("abdelhadi@gmail.com");
            txtProfilePhone.setText("Téléphone : 0612345678");
            txtProfileCity.setText("Ville : Marrakech");
            txtRating.setText("★ 4.9 / 5 (12 avis)");
            return;
        }

        SharedPreferences sessionPrefs = getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE);
        SharedPreferences profilePrefs = getSharedPreferences("RentEasyProfile", MODE_PRIVATE);

        String name = profilePrefs.getString("name", sessionPrefs.getString("userName", "Abde El Hadi"));
        String email = sessionPrefs.getString("userEmail", "abdelhadi@gmail.com");
        String phone = profilePrefs.getString("phone", sessionPrefs.getString("userPhone", "0612345678"));
        String city = profilePrefs.getString("city", sessionPrefs.getString("userCity", "Marrakech"));

        txtProfileName.setText(name);
        txtProfileEmail.setText(email);
        txtProfilePhone.setText("Téléphone : " + phone);
        txtProfileCity.setText("Ville : " + city);
        txtRating.setText("★ 4.9 / 5 (12 avis)");
    }
}