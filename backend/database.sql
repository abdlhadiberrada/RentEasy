CREATE DATABASE RentEasy;

USE RentEasy;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100),
    email VARCHAR(150),
    password VARCHAR(255)
);