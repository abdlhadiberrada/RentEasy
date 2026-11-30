package com.example.renteasy.activities;

import android.app.Activity;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.renteasy.R;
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
            btnDemo.setOnClickListener(v -> launchDemo());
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

        Toast.makeText(this, "Connexion réussie", Toast.LENGTH_SHORT).show();
        launchDemo();
    }

    private void launchDemo() {
        getSharedPreferences(NavigationHelper.PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putInt("userId", 10)
                .putString("userName", "Abde El Hadi")
                .putString("userEmail", "abdelhadi@gmail.com")
                .putBoolean("isLoggedIn", true)
                .apply();

        NavigationHelper.onLoginSuccess(this);
    }
}