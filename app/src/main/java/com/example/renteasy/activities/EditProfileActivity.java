
package com.example.renteasy.activities;
import com.example.renteasy.R;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class EditProfileActivity extends Activity {

    private EditText edtEditName;
    private EditText edtEditPhone;
    private EditText edtEditCity;

    private Button btnSaveProfile;

    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        edtEditName = findViewById(R.id.edtEditName);
        edtEditPhone = findViewById(R.id.edtEditPhone);
        edtEditCity = findViewById(R.id.edtEditCity);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);

        preferences = getSharedPreferences(
                "RentEasyProfile", MODE_PRIVATE
        );

        // Récupération des anciennes informations
        edtEditName.setText(
                preferences.getString("name", "Wissal")
        );

        edtEditPhone.setText(
                preferences.getString("phone", "0600000000")
        );

        edtEditCity.setText(
                preferences.getString("city", "Marrakech")
        );

        btnSaveProfile.setOnClickListener(v -> saveProfile());
    }

    private void saveProfile() {

        String name = edtEditName.getText().toString().trim();
        String phone = edtEditPhone.getText().toString().trim();
        String city = edtEditCity.getText().toString().trim();

        if (name.isEmpty()) {
            edtEditName.setError("Nom obligatoire");
            return;
        }

        if (phone.isEmpty()) {
            edtEditPhone.setError("Téléphone obligatoire");
            return;
        }

        if (city.isEmpty()) {
            edtEditCity.setError("Ville obligatoire");
            return;
        }

        preferences.edit()
                .putString("name", name)
                .putString("phone", phone)
                .putString("city", city)
                .apply();

        Toast.makeText(this,
                "Profil modifié avec succès",
                Toast.LENGTH_SHORT).show();

        finish();
    }
}
