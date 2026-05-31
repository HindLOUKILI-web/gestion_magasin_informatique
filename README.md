# Loukili Store — Application de Gestion de Stock

Application de bureau Java pour la gestion du stock d'un magasin informatique.

## Technologies utilisées
- Java JDK 8
- JavaFX
- Hibernate 3.6
- MySQL
- NetBeans 8.2

## Structure du projet
- `src/entities/` — Entité Produit (JPA)
- `src/util/` — Configuration Hibernate
- `src/service/` — Opérations CRUD
- `src/vue/` — Interface JavaFX (FXML + Controller)
- `src/main/` — Point d'entrée
- `script_sql.sql` — Script de création de la base de données

## Installation et configuration
1. Importer le script SQL dans MySQL Workbench
2. Modifier `hibernate.cfg.xml` avec votre mot de passe MySQL
3. Ajouter les JARs Hibernate 3.6 et MySQL Connector 5.1.49
4. Lancer `main.Main`

## Fonctionnalités
- Ajouter, modifier, supprimer des produits
- Recherche en temps réel par libellé ou catégorie
- Alerte automatique si stock inférieur ou égal à 5