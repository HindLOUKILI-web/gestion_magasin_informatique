package vue;

import entities.Produit;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import service.ProduitService;

public class GestionController implements Initializable {

    // --- Champs du formulaire ---
    @FXML private TextField codeField;
    @FXML private TextField libelleField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private TextField quantiteField;
    @FXML private TextField   prixField;
    @FXML private CheckBox disponibleCheck;
    @FXML private TextField searchField;

    // --- Tableau ---
    @FXML private TableView<Produit> tableView;
    @FXML private TableColumn<Produit, Integer> colId;
    @FXML private TableColumn<Produit, String>  colCode;
    @FXML private TableColumn<Produit, String>  colLibelle;
    @FXML private TableColumn<Produit, String>  colType;
    @FXML private TableColumn<Produit, Integer> colQuantite;
    @FXML private TableColumn<Produit, Double> colPrix;
    @FXML private TableColumn<Produit, Boolean> colDispo;

    private ProduitService service = new ProduitService();
    private int selectedId = -1;// -1 = aucun produit séléctionné

    // initialize() - appelé automatiquement au démarrage 
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Remplir le ComboBox des types
        typeCombo.setItems(FXCollections.observableArrayList(
            "Clavier", "Souris", "Écran", "Imprimante", "Clé USB",
            "Disque Dur", "Carte Graphique", "Processeur", 
            "Autre", "Carte Mère", "Casque", "Cable"
        ));

        // Lier les colonnes aux proprietes de Produit
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colLibelle.setCellValueFactory(new PropertyValueFactory<>("libelle"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colQuantite.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        colDispo.setCellValueFactory(new PropertyValueFactory<>("disponible"));

        // Clic sur une ligne -> remplir le formulaire
        tableView.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) remplirFormulaire(newVal);
            }
        );

        //charger le produit au démarrage
        chargerProduits();
    }

    //chargerProduits() - charge la liste + vérifie stock
    private void chargerProduits() {
    List<Produit> liste = service.listerTous();
    tableView.setItems(FXCollections.observableArrayList(liste));

    // - Alerte stock faible ( quantité <= 5)-
    StringBuilder alerteMsg = new StringBuilder();
    for (Produit p : liste) {
        if (p.getQuantite() <= 5) {
            alerteMsg.append("⚠️ ")
                     .append(p.getLibelle())
                     .append(" → quantité : ")
                     .append(p.getQuantite())
                     .append("\n");
        }
    }

    // Afficher l'alerte seulement s'il y a des produits concernés 
    if (alerteMsg.length() > 0) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Stock Faible !");
        alert.setHeaderText("Attention - les produits suivants ont un stock ≤ 5 :");
        alert.setContentText(alerteMsg.toString());
        alert.showAndWait();
    }
}

    // remplirFormulaire() - remplit le formulaire au clic
    private void remplirFormulaire(Produit p) {
        selectedId = p.getId();
        codeField.setText(p.getCode());
        libelleField.setText(p.getLibelle());
        typeCombo.setValue(p.getType());
        quantiteField.setText(String.valueOf(p.getQuantite()));
        prixField.setText(String.valueOf(p.getPrix()));
        disponibleCheck.setSelected(p.isDisponible());
    }

    //viderFormulaire() - remet tout à zéro
    private void viderFormulaire() {
        selectedId = -1;
        codeField.clear();
        libelleField.clear();
        typeCombo.setValue(null);
        quantiteField.clear();
        prixField.clear();
        disponibleCheck.setSelected(false);
        
    }

    // onAjouter() - bouton Ajouter
    @FXML
    private void onAjouter() {
        // Vérification des champs obligatoires
        if (codeField.getText().isEmpty() || libelleField.getText().isEmpty()) {
            afficherAlerte(Alert.AlertType.WARNING, "Erreur", "Code et Libellé sont obligatoires.");
            return;
        }
         // Lire la quantité (0 par défaut si vide)
         int quantite = 0;
        try {
            quantite = Integer.parseInt(quantiteField.getText().trim());
        } catch (NumberFormatException e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "La quantité doit être un nombre entier !");
            return;
        }
        
        // Lire le prix (0.0 par défaut si vide)
        double prix = 0.0;
        try {
            if (!prixField.getText().isEmpty())
                prix = Double.parseDouble(prixField.getText().trim());
        } catch (NumberFormatException e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Le prix doit être un nombre (ex: 299.99) !");
            return;
        }
         
        // Créer et sauvegarder le produit
        Produit p = new Produit(
            codeField.getText().trim(),
            libelleField.getText().trim(),
            typeCombo.getValue() != null ? typeCombo.getValue() : "Autre",
            quantite,// variable locale 
            disponibleCheck.isSelected(),
            prix // variable locale 
        );
        service.ajouter(p);
        chargerProduits();
        viderFormulaire();
        afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Produit ajouté avec succès !");
    }

    // onModifier() - bouton Modifier
    @FXML
    private void onModifier() {
        if (selectedId == -1) {
            afficherAlerte(Alert.AlertType.WARNING, "Info", "Sélectionne un produit dans le tableau.");
            return;
        }
        
        int quantite;
        try {
            quantite = Integer.parseInt(quantiteField.getText().trim());
        } catch (NumberFormatException e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "La quantité doit être un nombre entier !");
            return;
        }

        double prix = 0.0;
        try {
            if (!prixField.getText().isEmpty())
                prix = Double.parseDouble(prixField.getText().trim());
        } catch (NumberFormatException e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Le prix doit être un nombre (ex: 299.99) !");
            return;
        }
        
        Produit p = new Produit(
            codeField.getText().trim(),
            libelleField.getText().trim(),
            typeCombo.getValue(),
            quantite,
            disponibleCheck.isSelected(),
            prix
        );
        p.setId(selectedId);
        service.modifier(p);
        chargerProduits();
        viderFormulaire();
        afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Produit modifié avec succès !");
    }

    // onSupprime() - bouton Supprimer
    @FXML
    private void onSupprimer() {
        if (selectedId == -1) {
            afficherAlerte(Alert.AlertType.WARNING, "Info", "Sélectionne un produit dans le tableau.");
            return;
        }
        // Demander confirmation avant de supprimer
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setContentText("Voulez-vous vraiment supprimer ce produit ?");
        if (confirm.showAndWait().get() == ButtonType.OK) {
            service.supprimer(selectedId);
            chargerProduits();
            viderFormulaire();
        }
    }

    // onActualiser() - bouton Actualiser
    @FXML
    private void onActualiser() {
        chargerProduits();// déclenche aussi la vérification du stock faible
        viderFormulaire();
    }

    // onSearch() - barre de recherche en temps réel
    @FXML
    private void onSearch() {
        String mot = searchField.getText().trim();
        if (mot.isEmpty()) {
            chargerProduits();
        } else {
            tableView.setItems(FXCollections.observableArrayList(service.rechercher(mot)));
        }
    }

    // afficherAlerte() - méthode utilitaire réutlisable
    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.showAndWait();
    }
}