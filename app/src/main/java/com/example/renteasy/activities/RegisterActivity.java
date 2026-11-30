package com.example.renteasy.activities;

import android.app.Activity;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.renteasy.R;
import com.example.renteasy.utils.NavigationHelper;

public class RegisterActivity extends Activity {

    private EditText edtName, edtRegEmail, edtPhone, edtCity;
    private EditText edtRegPassword, edtConfirmPassword;
    private CheckBox checkTerms;
    private Button btnRegister;
    private TextView txtLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        edtName = findViewById(R.id.edtName);
        edtRegEmail = findViewById(R.id.edtRegEmail);
        edtPhone = findViewById(R.id.edtPhone);
        edtCity = findViewById(R.id.edtCity);
        edtRegPassword = findViewById(R.id.edtRegPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        checkTerms = findViewById(R.id.checkTerms);
        btnRegister = findViewById(R.id.btnRegister);
        txtLogin = findViewById(R.id.txtLogin);

        btnRegister.setOnClickListener(v -> register());
        txtLogin.setOnClickListener(v -> NavigationHelper.goBack(this));
    }

    private void register() {
        String name = edtName.getText().toString().trim();
        String email = edtRegEmail.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();
        String city = edtCity.getText().toString().trim();
        String password = edtRegPassword.getText().toString();
        String confirm = edtConfirmPassword.getText().toString();

        if (name.isEmpty()) {
            edtName.setError("Nom obligatoire");
            edtName.requestFocus();
            return;
        }

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtRegEmail.setError("Email invalide");
            edtRegEmail.requestFocus();
            return;
        }

        if (phone.isEmpty()) {
            edtPhone.setError("Téléphone obligatoire");
            edtPhone.requestFocus();
            return;
        }

        if (city.isEmpty()) {
            edtCity.setError("Ville obligatoire");
            edtCity.requestFocus();
            return;
        }

        if (password.length() < 6) {
            edtRegPassword.setError("Minimum 6 caractères");
            edtRegPassword.requestFocus();
            return;
        }

        if (!password.equals(confirm)) {
            edtConfirmPassword.setError("Les mots de passe ne correspondent pas");
            edtConfirmPassword.requestFocus();
            return;
        }

        if (!checkTerms.isChecked()) {
            Toast.makeText(this, "Veuillez accepter les conditions", Toast.LENGTH_SHORT).show();
            return;
        }

        getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putInt("userId", 10)
                .putString("userName", name)
                .putString("userEmail", email)
                .putString("userPhone", phone)
                .putString("userCity", city)
                .apply();

        Toast.makeText(this, "Inscription réussie ! Connectez-vous.", Toast.LENGTH_SHORT).show();
        NavigationHelper.fromRegisterToLogin(this, email);
    }
}