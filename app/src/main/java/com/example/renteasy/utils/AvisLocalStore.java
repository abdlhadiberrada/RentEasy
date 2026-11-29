package com.example.renteasy.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.renteasy.models.Avis;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Stockage LOCAL temporaire des avis. À remplacer par les appels API. */
public class AvisLocalStore {

    private static final String PREF = "RentEasyAvis";
    private final SharedPreferences prefs;

    public AvisLocalStore(Context c) {
        prefs = c.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    private JSONArray readAll() {
        try { return new JSONArray(prefs.getString("list", "[]")); }
        catch (Exception e) { return new JSONArray(); }
    }

    public List<Avis> listForOwner(long ownerId) {
        List<Avis> result = new ArrayList<>();
        JSONArray all = readAll();
        for (int i = all.length() - 1; i >= 0; i--) {   // plus récents d'abord
            JSONObject o = all.optJSONObject(i);
            if (o != null && o.optLong("ownerId") == ownerId) {
                result.add(new Avis(o.optLong("ownerId"), o.optLong("reservationId", -1),
                        o.optString("author"), (float) o.optDouble("rating"),
                        o.optString("comment"), o.optLong("date")));
            }
        }
        return result;
    }

    public boolean existsForReservation(long reservationId) {
        if (reservationId < 0) return false;
        JSONArray all = readAll();
        for (int i = 0; i < all.length(); i++) {
            JSONObject o = all.optJSONObject(i);
            if (o != null && o.optLong("reservationId", -1) == reservationId) return true;
        }
        return false;
    }

    public void add(Avis a) {
        try {
            JSONObject o = new JSONObject();
            o.put("ownerId", a.ownerId);
            o.put("reservationId", a.reservationId);
            o.put("author", a.author);
            o.put("rating", a.rating);
            o.put("comment", a.comment);
            o.put("date", a.date);
            JSONArray all = readAll();
            all.put(o);
            prefs.edit().putString("list", all.toString()).apply();
        } catch (Exception ignored) { }
    }
}