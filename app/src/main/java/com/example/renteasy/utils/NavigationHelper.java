package com.example.renteasy.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import com.example.renteasy.activities.*;

public class NavigationHelper {

    public static final String PREFS_NAME = "RentEasySession";

    public static boolean isUserLoggedIn(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean("isLoggedIn", false);
    }

    // 1. SplashActivity -> Fin du lancement -> MainActivity (session vérifiée)
    public static void fromSplashToMain(Activity activity) {
        Intent intent = new Intent(activity, MainActivity.class);
        activity.startActivity(intent);
        activity.finish();
    }

    // 2. MainActivity -> Clic sur Se connecter -> LoginActivity
    public static void fromMainToLogin(Context ctx) {
        Intent intent = new Intent(ctx, LoginActivity.class);
        ctx.startActivity(intent);
    }

    // 3. LoginActivity -> Connexion réussie -> MainActivity (ou écran demandé via RG-01)
    public static void onLoginSuccess(Activity activity) {
        String redirectTarget = activity.getIntent().getStringExtra("REDIRECT_TARGET");
        int objetId = activity.getIntent().getIntExtra("objetId", -1);

        Intent nextIntent;
        if ("ReservationActivity".equals(redirectTarget) && objetId != -1) {
            nextIntent = new Intent(activity, ReservationActivity.class);
            nextIntent.putExtra("objetId", objetId);
        } else if ("MesAnnoncesActivity".equals(redirectTarget)) {
            nextIntent = new Intent(activity, MesAnnoncesActivity.class);
        } else if ("FavorisActivity".equals(redirectTarget)) {
            nextIntent = new Intent(activity, FavorisActivity.class);
        } else {
            nextIntent = new Intent(activity, MainActivity.class);
            nextIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        }

        activity.startActivity(nextIntent);
        activity.finish();
    }

    // 4. LoginActivity -> Clic sur Créer un compte -> RegisterActivity
    public static void fromLoginToRegister(Context ctx) {
        ctx.startActivity(new Intent(ctx, RegisterActivity.class));
    }

    // 5. RegisterActivity -> Inscription réussie -> LoginActivity (e-mail)
    public static void fromRegisterToLogin(Activity activity, String email) {
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.putExtra("email", email);
        activity.startActivity(intent);
        activity.finish();
    }

    // 6. MainActivity -> Clic sur une catégorie ou la recherche -> CatalogueActivity (catégorie, mot-clé)
    public static void fromMainToCatalogue(Context ctx, String categorie, String motCle) {
        Intent intent = new Intent(ctx, CatalogueActivity.class);
        if (categorie != null) intent.putExtra("categorie", categorie);
        if (motCle != null) intent.putExtra("motCle", motCle);
        ctx.startActivity(intent);
    }

    // 7. MainActivity / CatalogueActivity -> Clic sur un objet -> ObjetDetailActivity (objetId)
    public static void toObjetDetail(Context ctx, int objetId) {
        Intent intent = new Intent(ctx, ObjetDetailActivity.class);
        intent.putExtra("objetId", objetId);
        ctx.startActivity(intent);
    }

    // 8. MainActivity -> Menu Favoris -> FavorisActivity
    public static void fromMainToFavoris(Context ctx) {
        ctx.startActivity(new Intent(ctx, FavorisActivity.class));
    }

    // 9. FavorisActivity -> Clic sur un favori -> ObjetDetailActivity (objetId)
    public static void fromFavorisToObjetDetail(Context ctx, int objetId) {
        toObjetDetail(ctx, objetId);
    }

    // 10. ObjetDetailActivity -> Clic sur le propriétaire -> ProfileActivity (userId)
    public static void fromObjetDetailToProfile(Context ctx, int userId) {
        Intent intent = new Intent(ctx, ProfileActivity.class);
        intent.putExtra("userId", userId);
        ctx.startActivity(intent);
    }

    // Menu Profil personnel -> ProfileActivity (sans userId ou userId = -1)
    public static void openMyProfile(Context ctx) {
        Intent intent = new Intent(ctx, ProfileActivity.class);
        intent.putExtra("userId", -1);
        ctx.startActivity(intent);
    }

    // 11. ProfileActivity -> Clic sur Voir les avis -> AvisListActivity (userId)
    public static void fromProfileToAvisList(Context ctx, int userId) {
        Intent intent = new Intent(ctx, AvisListActivity.class);
        intent.putExtra("userId", userId);
        ctx.startActivity(intent);
    }

    // 12. ProfileActivity -> Clic sur Modifier (profil personnel) -> EditProfileActivity
    public static void fromProfileToEditProfile(Context ctx) {
        ctx.startActivity(new Intent(ctx, EditProfileActivity.class));
    }

    // 13. ObjetDetailActivity -> Clic sur Réserver -> ReservationActivity (ou LoginActivity si visiteur - RG-01)
    public static void fromObjetDetailToReservation(Context ctx, int objetId) {
        if (isUserLoggedIn(ctx)) {
            Intent intent = new Intent(ctx, ReservationActivity.class);
            intent.putExtra("objetId", objetId);
            ctx.startActivity(intent);
        } else {
            Intent loginIntent = new Intent(ctx, LoginActivity.class);
            loginIntent.putExtra("REDIRECT_TARGET", "ReservationActivity");
            loginIntent.putExtra("objetId", objetId);
            ctx.startActivity(loginIntent);
        }
    }

    // 14. ReservationActivity -> Demande envoyée -> MesLocationsActivity (reservationId)
    public static void fromReservationToMesLocations(Activity activity, int reservationId) {
        Intent intent = new Intent(activity, MesLocationsActivity.class);
        intent.putExtra("reservationId", reservationId);
        intent.putExtra("role", "locataire");
        activity.startActivity(intent);
        activity.finish();
    }

    // 15. MainActivity -> Menu Mes locations -> MesLocationsActivity (rôle : locataire OU propriétaire)
    public static void fromMainToMesLocations(Context ctx, String role) {
        Intent intent = new Intent(ctx, MesLocationsActivity.class);
        intent.putExtra("role", role != null ? role : "locataire");
        ctx.startActivity(intent);
    }

    // 16. MesLocationsActivity -> Clic sur une location -> ReservationDetailActivity (reservationId)
    public static void fromMesLocationsToDetail(Context ctx, int reservationId) {
        Intent intent = new Intent(ctx, ReservationDetailActivity.class);
        intent.putExtra("reservationId", reservationId);
        ctx.startActivity(intent);
    }

    // 17. ReservationDetailActivity -> Clic sur Laisser un avis (location terminée) -> AddAvisActivity (reservationId, proprietaireId)
    public static void fromReservationDetailToAddAvis(Context ctx, int reservationId, int proprietaireId) {
        Intent intent = new Intent(ctx, AddAvisActivity.class);
        intent.putExtra("reservationId", reservationId);
        intent.putExtra("proprietaireId", proprietaireId);
        ctx.startActivity(intent);
    }

    // 18. MainActivity -> Menu Mes annonces -> MesAnnoncesActivity
    public static void fromMainToMesAnnonces(Context ctx) {
        ctx.startActivity(new Intent(ctx, MesAnnoncesActivity.class));
    }

    // 19. MesAnnoncesActivity -> Clic sur Ajouter -> AddEditAnnonceActivity (mode création)
    public static void fromMesAnnoncesToCreate(Context ctx) {
        Intent intent = new Intent(ctx, AddEditAnnonceActivity.class);
        intent.putExtra("MODE", "CREATE");
        ctx.startActivity(intent);
    }

    // 20. MesAnnoncesActivity -> Clic sur une annonce ou Modifier -> AddEditAnnonceActivity (mode modification, objetId)
    public static void fromMesAnnoncesToEdit(Context ctx, int objetId) {
        Intent intent = new Intent(ctx, AddEditAnnonceActivity.class);
        intent.putExtra("MODE", "EDIT");
        intent.putExtra("objetId", objetId);
        ctx.startActivity(intent);
    }

    // 21. MesAnnoncesActivity -> Menu contextuel Gérer les dates -> BloquerDatesActivity (objetId)
    public static void fromMesAnnoncesToBloquerDates(Context ctx, int objetId, String objetTitre) {
        Intent intent = new Intent(ctx, BloquerDatesActivity.class);
        intent.putExtra("objetId", objetId);
        intent.putExtra("objetTitre", objetTitre);
        ctx.startActivity(intent);
    }

    // 22. MainActivity -> Menu Demandes reçues -> DemandesRecuesActivity
    public static void fromMainToDemandesRecues(Context ctx) {
        ctx.startActivity(new Intent(ctx, DemandesRecuesActivity.class));
    }

    // 23. DemandesRecuesActivity / Notification -> Clic -> ReservationDetailActivity (reservationId)
    public static void toReservationDetail(Context ctx, int reservationId) {
        Intent intent = new Intent(ctx, ReservationDetailActivity.class);
        intent.putExtra("reservationId", reservationId);
        ctx.startActivity(intent);
    }

    // 24. Tous les écrans -> Bouton Retour -> Écran précédent
    public static void goBack(Activity activity) {
        activity.finish();
    }
}