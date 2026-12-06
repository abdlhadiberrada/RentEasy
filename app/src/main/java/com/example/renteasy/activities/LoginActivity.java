package com.example.renteasy.activities;

import android.app.Activity;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.renteasy.R;
import com.example.renteasy.database.DatabaseHelper;
import com.example.renteasy.utils.NavigationHelper;

public class LoginActivity extends Activity {

    private EditText edtEmail, edtPassword;
    private Button btnLogin, btnDemo;
    private TextView txtRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnDemo = findViewById(R.id.btnDemo);
        txtRegister = findViewById(R.id.txtRegister);

        if (getIntent() != null && getIntent().hasExtra("email")) {
            String emailRecu = getIntent().getStringExtra("email");
            if (emailRecu != null) {
                edtEmail.setText(emailRecu);
            }
        }

        btnLogin.setOnClickListener(v -> login());

        if (btnDemo != null) {
            btnDemo.setText("Explorer en tant que visiteur");
            btnDemo.setOnClickListener(v -> {
                getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                        .edit()
                        .putBoolean("isLoggedIn", false)
                        .putInt("userId", -1)
                        .apply();
                NavigationHelper.fromSplashToMain(this);
            });
        }

        txtRegister.setOnClickListener(v -> NavigationHelper.fromLoginToRegister(this));
    }

    private void login() {
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString();

        if (email.isEmpty()) {
            edtEmail.setError("Entrez votre email");
            edtEmail.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Email invalide");
            edtEmail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            edtPassword.setError("Entrez votre mot de passe");
            edtPassword.requestFocus();
            return;
        }

        DatabaseHelper.UserRecord user = DatabaseHelper.getInstance(this).loginUser(email, password);
        if (user == null) {
            Toast.makeText(this, "E-mail ou mot de passe incorrect (ou créez un compte).", Toast.LENGTH_LONG).show();
            return;
        }

        getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putInt("userId", user.id)
                .putString("userName", user.nom)
                .putString("userEmail", user.email)
                .putString("userPhone", user.telephone)
                .putString("userCity", user.ville)
                .putBoolean("isLoggedIn", true)
                .apply();

        Toast.makeText(this, "Bienvenue " + user.nom + " !", Toast.LENGTH_SHORT).show();
        NavigationHelper.onLoginSuccess(this);
    }
}