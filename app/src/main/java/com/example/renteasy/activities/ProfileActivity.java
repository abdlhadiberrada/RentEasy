
package com.example.renteasy.activities;
import com.example.renteasy.R;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class ProfileActivity extends Activity {

    private TextView txtAvatar;
    private TextView txtProfileName, txtProfileEmail;
    private TextView txtProfilePhone, txtProfileCity;
    private TextView txtRating;

    private Button btnReviews, btnEditProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        txtAvatar = findViewById(R.id.txtAvatar);
        txtProfileName = findViewById(R.id.txtProfileName);
        txtProfileEmail = findViewById(R.id.txtProfileEmail);
        txtProfilePhone = findViewById(R.id.txtProfilePhone);
        txtProfileCity = findViewById(R.id.txtProfileCity);
        txtRating = findViewById(R.id.txtRating);

        btnReviews = findViewById(R.id.btnReviews);
        btnEditProfile = findViewById(R.id.btnEditProfile);

        // Données de démonstration
        txtAvatar.setText("W");
        txtProfileName.setText("Wissal");
        txtProfileEmail.setText("wissal@example.com");
        txtProfilePhone.setText("Téléphone : 0600000000");
        txtProfileCity.setText("Ville : Marrakech");
        txtRating.setText("★ 0.0 / 5");

        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ProfileActivity.this,
                    EditProfileActivity.class
            );

            intent.putExtra("name", txtProfileName.getText().toString());
            intent.putExtra("phone", "0600000000");
            intent.putExtra("city", "Marrakech");

            startActivity(intent);
        });

        btnReviews.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ProfileActivity.this,
                    AvisListActivity.class
            );
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (txtProfileName != null) {
            String name = getSharedPreferences(
                    "RentEasyProfile", MODE_PRIVATE
            ).getString("name", "Wissal");

            String phone = getSharedPreferences(
                    "RentEasyProfile", MODE_PRIVATE
            ).getString("phone", "0600000000");

            String city = getSharedPreferences(
                    "RentEasyProfile", MODE_PRIVATE
            ).getString("city", "Marrakech");

            txtProfileName.setText(name);
            txtProfilePhone.setText("Téléphone : " + phone);
            txtProfileCity.setText("Ville : " + city);
        }
    }
}
