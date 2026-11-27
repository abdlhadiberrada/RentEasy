
const express = require("express");
const cors = require("cors");
const db = require("./db");

const app = express();

app.use(cors());
app.use(express.json());

// Test de connexion Android + MySQL
app.get("/test", (req, res) => {

    console.log("REQUETE RECUE DEPUIS ANDROID");

    db.query("SELECT 1 AS resultat", (err, result) => {

        if (err) {
            console.log("Erreur MySQL :", err.message);

            return res.status(500).json({
                erreur: err.message
            });
        }

        console.log("MySQL OK :", result);

        res.json(result);
    });
});

// Démarrage du serveur
app.listen(3000, "0.0.0.0", () => {
    console.log("Serveur lancé sur le port 3000");
});
