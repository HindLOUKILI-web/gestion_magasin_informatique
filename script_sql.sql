CREATE DATABASE gestion_stock;
USE gestion_stock;

CREATE TABLE produit (
    id INT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(20) NOT NULL,
    libelle VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    quantite INT NOT NULL,
    prix DOUBLE NOT NULL DEFAULT 0,
    disponible BOOLEAN NOT NULL
);