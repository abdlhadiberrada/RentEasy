package com.example.renteasy.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    /** true = pas encore de backend : connexion / inscription simulées. Mettre false quand l'API est prête. */
    public static final boolean DEMO_MODE = true;

    private static final String PREF = "RentEasySession";
    private static final String ACCOUNTS = "RentEasyAccounts";
    private final SharedPreferences prefs;
    private final SharedPreferences accounts;

    public SessionManager(Context context) {
        Context app = context.getApplicationContext();
        prefs = app.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        accounts = app.getSharedPreferences(ACCOUNTS, Context.MODE_PRIVATE);
    }

    public boolean isLoggedIn() { return prefs.getBoolean("logged", false); }
    public long getUserId() { return prefs.getLong("userId", -1); }
    public String getName() { return prefs.getString("name", ""); }
    public String getEmail() { return prefs.getString("email", ""); }
    public String getPhone() { return prefs.getString("phone", ""); }
    public String getCity() { return prefs.getString("city", ""); }
    public String getPhoto() { return prefs.getString("photo", null); }

    public void saveSession(long userId, String name, String email, String phone, String city) {
        prefs.edit().putBoolean("logged", true).putLong("userId", userId)
                .putString("name", name).putString("email", email)
                .putString("phone", phone).putString("city", city).apply();
    }

    public void updateProfile(String name, String phone, String city, String photo) {
        prefs.edit().putString("name", name).putString("phone", phone)
                .putString("city", city).putString("photo", photo).apply();
    }

    public void logout() { prefs.edit().clear().apply(); }

    // ----- Mode démo uniquement (aucun mot de passe n'est stocké) -----
    public void saveRegisteredAccount(String name, String email, String phone, String city) {
        String k = email.toLowerCase();
        accounts.edit().putString(k + "_name", name).putString(k + "_phone", phone)
                .putString(k + "_city", city).apply();
    }

    public void loginDemo(String email) {
        String k = email.toLowerCase();
        String name = accounts.getString(k + "_name", null);
        if (name == null) name = email.substring(0, email.indexOf('@'));
        long id = k.hashCode() & 0x7fffffffL;
        saveSession(id, name, email, accounts.getString(k + "_phone", ""), accounts.getString(k + "_city", ""));
    }
}
