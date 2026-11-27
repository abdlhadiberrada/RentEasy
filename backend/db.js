const mysql = require("mysql2");

const db = mysql.createConnection({
    host: "localhost",
    user: "root",
    password: "",
    database: "renteasy",
    port: 3306
});

db.connect((err) => {
    if (err) {
        console.log("Erreur de connexion :", err);
        return;
    }

    console.log("MySQL connecté avec succès !");
});

module.exports = db;