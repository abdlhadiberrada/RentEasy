package com.example.renteasy.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.renteasy.models.Annonce;
import com.example.renteasy.models.Avis;
import com.example.renteasy.models.ObjetItem;
import com.example.renteasy.models.PeriodeIndisponible;
import com.example.renteasy.models.ReservationItem;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "renteasy.db";
    private static final int DATABASE_VERSION = 1;

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Table users (aucune donnée pré-remplie)
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nom TEXT NOT NULL," +
                "email TEXT NOT NULL UNIQUE," +
                "mot_de_passe TEXT NOT NULL," +
                "telephone TEXT NOT NULL," +
                "ville TEXT NOT NULL," +
                "photo_url TEXT DEFAULT ''" +
                ")");

        // 2. Table objets / annonces
        db.execSQL("CREATE TABLE objets (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "proprietaire_id INTEGER NOT NULL," +
                "titre TEXT NOT NULL," +
                "description TEXT NOT NULL," +
                "categorie TEXT NOT NULL," +
                "etat TEXT NOT NULL," +
                "prix_par_jour REAL NOT NULL," +
                "caution REAL DEFAULT 0," +
                "ville TEXT NOT NULL," +
                "photo_url TEXT DEFAULT ''," +
                "statut TEXT DEFAULT 'Disponible'," +
                "FOREIGN KEY(proprietaire_id) REFERENCES users(id) ON DELETE CASCADE" +
                ")");

        // 3. Table favoris
        db.execSQL("CREATE TABLE favoris (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "objet_id INTEGER NOT NULL," +
                "UNIQUE(user_id, objet_id)," +
                "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE," +
                "FOREIGN KEY(objet_id) REFERENCES objets(id) ON DELETE CASCADE" +
                ")");

        // 4. Table periodes_indisponibles
        db.execSQL("CREATE TABLE periodes_indisponibles (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "objet_id INTEGER NOT NULL," +
                "date_debut TEXT NOT NULL," +
                "date_fin TEXT NOT NULL," +
                "motif TEXT DEFAULT 'Blocage manuel'," +
                "FOREIGN KEY(objet_id) REFERENCES objets(id) ON DELETE CASCADE" +
                ")");

        // 5. Table reservations
        db.execSQL("CREATE TABLE reservations (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "objet_id INTEGER NOT NULL," +
                "locataire_id INTEGER NOT NULL," +
                "proprietaire_id INTEGER NOT NULL," +
                "date_debut TEXT NOT NULL," +
                "date_fin TEXT NOT NULL," +
                "prix_total REAL NOT NULL," +
                "statut TEXT DEFAULT 'En attente'," +
                "FOREIGN KEY(objet_id) REFERENCES objets(id) ON DELETE CASCADE," +
                "FOREIGN KEY(locataire_id) REFERENCES users(id) ON DELETE CASCADE," +
                "FOREIGN KEY(proprietaire_id) REFERENCES users(id) ON DELETE CASCADE" +
                ")");

        // 6. Table avis
        db.execSQL("CREATE TABLE avis (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "reservation_id INTEGER NOT NULL UNIQUE," +
                "auteur_id INTEGER NOT NULL," +
                "proprietaire_id INTEGER NOT NULL," +
                "note REAL NOT NULL," +
                "commentaire TEXT NOT NULL," +
                "date_creation INTEGER NOT NULL," +
                "FOREIGN KEY(reservation_id) REFERENCES reservations(id) ON DELETE CASCADE," +
                "FOREIGN KEY(auteur_id) REFERENCES users(id) ON DELETE CASCADE," +
                "FOREIGN KEY(proprietaire_id) REFERENCES users(id) ON DELETE CASCADE" +
                ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS avis");
        db.execSQL("DROP TABLE IF EXISTS reservations");
        db.execSQL("DROP TABLE IF EXISTS periodes_indisponibles");
        db.execSQL("DROP TABLE IF EXISTS favoris");
        db.execSQL("DROP TABLE IF EXISTS objets");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    // =========================================================================
    // 1. UTILISATEURS (Register, Login, Profile, EditProfile)
    // =========================================================================

    public long registerUser(String nom, String email, String motDePasse, String telephone, String ville) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nom", nom);
        values.put("email", email.toLowerCase().trim());
        values.put("mot_de_passe", motDePasse);
        values.put("telephone", telephone);
        values.put("ville", ville);
        values.put("photo_url", "");
        try {
            return db.insertOrThrow("users", null, values);
        } catch (Exception e) {
            return -1; // Email déjà existant
        }
    }

    public UserRecord loginUser(String email, String motDePasse) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id, nom, email, telephone, ville, photo_url FROM users WHERE LOWER(email) = ? AND mot_de_passe = ?",
                new String[]{email.toLowerCase().trim(), motDePasse}
        );
        UserRecord user = null;
        if (c.moveToFirst()) {
            user = new UserRecord(
                    c.getInt(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getString(4), c.getString(5)
            );
        }
        c.close();
        return user;
    }

    public UserRecord getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id, nom, email, telephone, ville, photo_url FROM users WHERE id = ?",
                new String[]{String.valueOf(userId)}
        );
        UserRecord user = null;
        if (c.moveToFirst()) {
            user = new UserRecord(
                    c.getInt(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getString(4), c.getString(5)
            );
        }
        c.close();
        return user;
    }

    public boolean updateUserProfile(int userId, String nom, String telephone, String ville, String photoUrl) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nom", nom);
        values.put("telephone", telephone);
        values.put("ville", ville);
        if (photoUrl != null && !photoUrl.isEmpty()) {
            values.put("photo_url", photoUrl);
        }
        return db.update("users", values, "id = ?", new String[]{String.valueOf(userId)}) > 0;
    }

    public static class UserRecord {
        public final int id;
        public final String nom;
        public final String email;
        public final String telephone;
        public final String ville;
        public final String photoUrl;

        public UserRecord(int id, String nom, String email, String telephone, String ville, String photoUrl) {
            this.id = id;
            this.nom = nom;
            this.email = email;
            this.telephone = telephone;
            this.ville = ville;
            this.photoUrl = photoUrl;
        }
    }

    // =========================================================================
    // 2. OBJETS / ANNONCES
    // =========================================================================

    public long addAnnonce(int proprietaireId, String titre, String description, String categorie,
                           String etat, double prixParJour, double caution,
                           String ville, String photoUrl) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("proprietaire_id", proprietaireId);
        values.put("titre", titre);
        values.put("description", description);
        values.put("categorie", categorie);
        values.put("etat", etat);
        values.put("prix_par_jour", prixParJour);
        values.put("caution", caution);
        values.put("ville", ville);
        values.put("photo_url", photoUrl != null ? photoUrl : "");
        values.put("statut", "Disponible");
        return db.insert("objets", null, values);
    }

    public boolean updateAnnonce(int id, String titre, String description, String categorie,
                                 String etat, double prixParJour, double caution,
                                 String ville, String photoUrl) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("titre", titre);
        values.put("description", description);
        values.put("categorie", categorie);
        values.put("etat", etat);
        values.put("prix_par_jour", prixParJour);
        values.put("caution", caution);
        values.put("ville", ville);
        if (photoUrl != null && !photoUrl.isEmpty()) {
            values.put("photo_url", photoUrl);
        }
        return db.update("objets", values, "id = ?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean updateAnnonceStatut(int id, String statut) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("statut", statut);
        return db.update("objets", values, "id = ?", new String[]{String.valueOf(id)}) > 0;
    }

    public boolean deleteAnnonce(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("objets", "id = ?", new String[]{String.valueOf(id)}) > 0;
    }

    public Annonce getAnnonceById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM objets WHERE id = ?", new String[]{String.valueOf(id)});
        Annonce a = null;
        if (c.moveToFirst()) {
            a = cursorToAnnonce(c);
        }
        c.close();
        return a;
    }

    public List<Annonce> getAllAnnoncesDisponibles() {
        List<Annonce> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM objets WHERE statut = 'Disponible' ORDER BY id DESC", null);
        while (c.moveToNext()) {
            list.add(cursorToAnnonce(c));
        }
        c.close();
        return list;
    }

    public List<Annonce> getAnnoncesByProprietaire(int proprietaireId) {
        List<Annonce> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM objets WHERE proprietaire_id = ? ORDER BY id DESC",
                new String[]{String.valueOf(proprietaireId)}
        );
        while (c.moveToNext()) {
            list.add(cursorToAnnonce(c));
        }
        c.close();
        return list;
    }

    private Annonce cursorToAnnonce(Cursor c) {
        return new Annonce(
                c.getInt(c.getColumnIndexOrThrow("id")),
                c.getInt(c.getColumnIndexOrThrow("proprietaire_id")),
                c.getString(c.getColumnIndexOrThrow("titre")),
                c.getString(c.getColumnIndexOrThrow("description")),
                c.getString(c.getColumnIndexOrThrow("categorie")),
                c.getString(c.getColumnIndexOrThrow("etat")),
                c.getDouble(c.getColumnIndexOrThrow("prix_par_jour")),
                c.getDouble(c.getColumnIndexOrThrow("caution")),
                c.getString(c.getColumnIndexOrThrow("ville")),
                c.getString(c.getColumnIndexOrThrow("photo_url")),
                c.getString(c.getColumnIndexOrThrow("statut"))
        );
    }

    // =========================================================================
    // 3. FAVORIS
    // =========================================================================

    public boolean isFavori(int userId, int objetId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id FROM favoris WHERE user_id = ? AND objet_id = ?",
                new String[]{String.valueOf(userId), String.valueOf(objetId)}
        );
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    public boolean toggleFavori(int userId, int objetId) {
        if (isFavori(userId, objetId)) {
            removeFavori(userId, objetId);
            return false;
        } else {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("user_id", userId);
            values.put("objet_id", objetId);
            db.insert("favoris", null, values);
            return true;
        }
    }

    public void removeFavori(int userId, int objetId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("favoris", "user_id = ? AND objet_id = ?",
                new String[]{String.valueOf(userId), String.valueOf(objetId)});
    }

    public List<ObjetItem> getFavorisForUser(int userId) {
        List<ObjetItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT o.id, o.titre, o.categorie, o.prix_par_jour, o.ville, o.proprietaire_id " +
                        "FROM favoris f INNER JOIN objets o ON f.objet_id = o.id " +
                        "WHERE f.user_id = ? ORDER BY f.id DESC",
                new String[]{String.valueOf(userId)}
        );
        int ordre = 100;
        while (c.moveToNext()) {
            int objId = c.getInt(0);
            int propId = c.getInt(5);
            double note = getAverageRatingForOwner(propId);
            list.add(new ObjetItem(
                    objId, c.getString(1), c.getString(2),
                    c.getDouble(3), note, c.getString(4), ordre--, 0
            ));
        }
        c.close();
        return list;
    }

    // =========================================================================
    // 4. PÉRIODES INDISPONIBLES
    // =========================================================================

    public PeriodeIndisponible addPeriode(int objetId, String dateDebut, String dateFin, String motif) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("objet_id", objetId);
        values.put("date_debut", dateDebut);
        values.put("date_fin", dateFin);
        values.put("motif", motif);
        long id = db.insert("periodes_indisponibles", null, values);
        return new PeriodeIndisponible((int) id, objetId, dateDebut, dateFin, motif);
    }

    public List<PeriodeIndisponible> getPeriodesForObjet(int objetId) {
        List<PeriodeIndisponible> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id, objet_id, date_debut, date_fin, motif FROM periodes_indisponibles WHERE objet_id = ? ORDER BY id DESC",
                new String[]{String.valueOf(objetId)}
        );
        while (c.moveToNext()) {
            list.add(new PeriodeIndisponible(
                    c.getInt(0), c.getInt(1), c.getString(2), c.getString(3), c.getString(4)
            ));
        }
        c.close();
        return list;
    }

    public boolean deletePeriode(int periodeId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("periodes_indisponibles", "id = ?", new String[]{String.valueOf(periodeId)}) > 0;
    }

    // =========================================================================
    // 5. RÉSERVATIONS & LOCATIONS
    // =========================================================================

    public long createReservation(int objetId, int locataireId, int proprietaireId,
                                  String dateDebut, String dateFin, double prixTotal) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("objet_id", objetId);
        values.put("locataire_id", locataireId);
        values.put("proprietaire_id", proprietaireId);
        values.put("date_debut", dateDebut);
        values.put("date_fin", dateFin);
        values.put("prix_total", prixTotal);
        values.put("statut", "En attente");
        return db.insert("reservations", null, values);
    }

    public List<ReservationItem> getLocationsForLocataire(int locataireId, String statutFilter) {
        List<ReservationItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT r.id, r.proprietaire_id, o.titre, u.nom, r.date_debut, r.date_fin, r.prix_total, r.statut " +
                "FROM reservations r " +
                "INNER JOIN objets o ON r.objet_id = o.id " +
                "INNER JOIN users u ON r.proprietaire_id = u.id " +
                "WHERE r.locataire_id = ? ";
        List<String> args = new ArrayList<>();
        args.add(String.valueOf(locataireId));

        if (statutFilter != null && !"Tous".equalsIgnoreCase(statutFilter)) {
            sql += "AND r.statut = ? ";
            args.add(statutFilter);
        }
        sql += "ORDER BY r.id DESC";

        Cursor c = db.rawQuery(sql, args.toArray(new String[0]));
        while (c.moveToNext()) {
            list.add(new ReservationItem(
                    c.getInt(0),
                    c.getInt(1),
                    c.getString(2),
                    c.getString(3),
                    c.getString(4) + " - " + c.getString(5),
                    c.getDouble(6),
                    c.getString(7)
            ));
        }
        c.close();
        return list;
    }

    public List<ReservationItem> getDemandesRecuesForProprietaire(int proprietaireId) {
        List<ReservationItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT r.id, r.proprietaire_id, o.titre, u.nom, r.date_debut, r.date_fin, r.prix_total, r.statut " +
                        "FROM reservations r " +
                        "INNER JOIN objets o ON r.objet_id = o.id " +
                        "INNER JOIN users u ON r.locataire_id = u.id " +
                        "WHERE r.proprietaire_id = ? " +
                        "ORDER BY r.id DESC",
                new String[]{String.valueOf(proprietaireId)}
        );
        while (c.moveToNext()) {
            list.add(new ReservationItem(
                    c.getInt(0),
                    c.getInt(1),
                    c.getString(2),
                    c.getString(3),
                    c.getString(4) + " - " + c.getString(5),
                    c.getDouble(6),
                    c.getString(7)
            ));
        }
        c.close();
        return list;
    }

    public ReservationDetailRecord getReservationDetail(int reservationId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT r.id, r.objet_id, r.locataire_id, r.proprietaire_id, o.titre, " +
                        "p.nom AS prop_nom, l.nom AS loc_nom, r.date_debut, r.date_fin, r.prix_total, r.statut " +
                        "FROM reservations r " +
                        "INNER JOIN objets o ON r.objet_id = o.id " +
                        "INNER JOIN users p ON r.proprietaire_id = p.id " +
                        "INNER JOIN users l ON r.locataire_id = l.id " +
                        "WHERE r.id = ?",
                new String[]{String.valueOf(reservationId)}
        );
        ReservationDetailRecord rec = null;
        if (c.moveToFirst()) {
            rec = new ReservationDetailRecord(
                    c.getInt(0), c.getInt(1), c.getInt(2), c.getInt(3),
                    c.getString(4), c.getString(5), c.getString(6),
                    c.getString(7), c.getString(8), c.getDouble(9), c.getString(10)
            );
        }
        c.close();
        return rec;
    }

    public boolean updateReservationStatut(int reservationId, String nouveauStatut) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("statut", nouveauStatut);
        int rows = db.update("reservations", values, "id = ?", new String[]{String.valueOf(reservationId)});

        // RG-02 : Si Acceptée, bloquer automatiquement les dates dans periodes_indisponibles
        if (rows > 0 && "Acceptée".equals(nouveauStatut)) {
            ReservationDetailRecord detail = getReservationDetail(reservationId);
            if (detail != null) {
                addPeriode(detail.objetId, detail.dateDebut, detail.dateFin,
                        "Réservé (" + detail.locataireNom + ")");
            }
        }
        return rows > 0;
    }

    public static class ReservationDetailRecord {
        public final int id;
        public final int objetId;
        public final int locataireId;
        public final int proprietaireId;
        public final String objetTitre;
        public final String proprietaireNom;
        public final String locataireNom;
        public final String dateDebut;
        public final String dateFin;
        public final double prixTotal;
        public final String statut;

        public ReservationDetailRecord(int id, int objetId, int locataireId, int proprietaireId,
                                       String objetTitre, String proprietaireNom, String locataireNom,
                                       String dateDebut, String dateFin, double prixTotal, String statut) {
            this.id = id;
            this.objetId = objetId;
            this.locataireId = locataireId;
            this.proprietaireId = proprietaireId;
            this.objetTitre = objetTitre;
            this.proprietaireNom = proprietaireNom;
            this.locataireNom = locataireNom;
            this.dateDebut = dateDebut;
            this.dateFin = dateFin;
            this.prixTotal = prixTotal;
            this.statut = statut;
        }
    }

    // =========================================================================
    // 6. AVIS
    // =========================================================================

    public long addAvis(int reservationId, int auteurId, int proprietaireId, float note, String commentaire) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("reservation_id", reservationId);
        values.put("auteur_id", auteurId);
        values.put("proprietaire_id", proprietaireId);
        values.put("note", note);
        values.put("commentaire", commentaire);
        values.put("date_creation", System.currentTimeMillis());
        try {
            return db.insertOrThrow("avis", null, values);
        } catch (Exception e) {
            return -1;
        }
    }

    public boolean existsAvisForReservation(int reservationId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM avis WHERE reservation_id = ?",
                new String[]{String.valueOf(reservationId)});
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    public List<Avis> getAvisForOwner(int proprietaireId) {
        List<Avis> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT a.proprietaire_id, a.reservation_id, u.nom, a.note, a.commentaire, a.date_creation " +
                        "FROM avis a INNER JOIN users u ON a.auteur_id = u.id " +
                        "WHERE a.proprietaire_id = ? ORDER BY a.id DESC",
                new String[]{String.valueOf(proprietaireId)}
        );
        while (c.moveToNext()) {
            list.add(new Avis(
                    c.getLong(0), c.getLong(1), c.getString(2),
                    c.getFloat(3), c.getString(4), c.getLong(5)
            ));
        }
        c.close();
        return list;
    }

    public double getAverageRatingForOwner(int proprietaireId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT AVG(note) FROM avis WHERE proprietaire_id = ?",
                new String[]{String.valueOf(proprietaireId)}
        );
        double avg = 0.0;
        if (c.moveToFirst() && !c.isNull(0)) {
            avg = c.getDouble(0);
        }
        c.close();
        return avg;
    }
}