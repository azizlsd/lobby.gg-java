package org.example.controller;

import java.util.List;
import java.util.Optional;

import org.example.model.Categorie;
import org.example.model.Produit;
import org.example.service.CategorieService;
import org.example.service.ProduitService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

public class MarketplaceManagementController {

    // --- FXML Catégories ---
    @FXML private TableView<Categorie> categorieTable;
    @FXML private TableColumn<Categorie, Integer> catIdCol;
    @FXML private TableColumn<Categorie, String> catNomCol;
    @FXML private TableColumn<Categorie, String> catDescCol;
    @FXML private TableColumn<Categorie, Void> catActionsCol;
    @FXML private TextField categorieNomField;
    @FXML private TextField categorieDescField;

    // --- FXML Produits ---
    @FXML private TableView<Produit> produitTable;
    @FXML private TableColumn<Produit, Integer> prodIdCol;
    @FXML private TableColumn<Produit, String> prodNomCol, prodDescCol, prodCategorieCol;
    @FXML private TableColumn<Produit, Double> prodPrixCol;
    @FXML private TableColumn<Produit, Integer> prodQuantiteCol;
    @FXML private TableColumn<Produit, Void> prodActionsCol;
    @FXML private ComboBox<Categorie> filterCategorieCombo;

    private final CategorieService categorieService = new CategorieService();
    private final ProduitService produitService = new ProduitService();

    @FXML
    public void initialize() {
        // Initialisation colonnes Catégories
        catIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        catNomCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        catDescCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        setupCategorieActions();

        // Initialisation colonnes Produits
        prodIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        prodNomCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        prodDescCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        prodPrixCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        prodQuantiteCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
        prodCategorieCol.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        setupProduitActions();

        loadCategories();
        loadProduits();
    }

    // --- Logique Catégories ---
    @FXML
    private void loadCategories() {
        List<Categorie> categories = categorieService.afficherAll();
        ObservableList<Categorie> obsList = FXCollections.observableArrayList(categories);
        categorieTable.setItems(obsList);
        
        // Mettre à jour le filtre produit
        filterCategorieCombo.setItems(obsList);
    }

    @FXML
    private void handleAddCategorie() {
        showCategorieDialog(null);
    }

    private void setupCategorieActions() {
        catActionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("Supprimer");
            private final Button editBtn = new Button("Modifier");
            private final HBox container = new HBox(10, editBtn, deleteBtn);

            {
                deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                editBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
                
                deleteBtn.setOnAction(event -> {
                    Categorie c = getTableView().getItems().get(getIndex());
                    categorieService.supprimer(c.getId());
                    loadCategories();
                });

                editBtn.setOnAction(event -> {
                    Categorie c = getTableView().getItems().get(getIndex());
                    showCategorieDialog(c);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : container);
            }
        });
    }

    private void showCategorieDialog(Categorie existing) {
        boolean isEdit = existing != null;
        Dialog<Categorie> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Modifier Catégorie" : "Ajouter Catégorie");

        ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField name = new TextField();
        name.setPromptText("Nom");
        TextArea desc = new TextArea();
        desc.setPromptText("Description");
        desc.setPrefRowCount(3);

        grid.add(new Label("Nom:"), 0, 0);
        grid.add(name, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(desc, 1, 1);

        if (isEdit) {
            name.setText(existing.getName());
            desc.setText(existing.getDescription());
        }

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                String catName = name.getText().trim();
                String catDesc = desc.getText().trim();

                if (catName.length() < 3) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Le nom de la catégorie doit faire au moins 3 caractères.");
                    alert.showAndWait();
                    return null;
                }

                Categorie c = isEdit ? existing : new Categorie();
                c.setName(catName);
                c.setDescription(catDesc);
                return c;
            }
            return null;
        });

        Optional<Categorie> result = dialog.showAndWait();
        result.ifPresent(c -> {
            if (isEdit) {
                categorieService.modifier(c);
            } else {
                categorieService.ajouter(c);
            }
            loadCategories();
        });
    }

    // --- Logique Produits ---
    @FXML
    private void loadProduits() {
        produitTable.setItems(FXCollections.observableArrayList(produitService.afficherAll()));
    }

    @FXML
    private void handleFilterByCategorie() {
        Categorie selected = filterCategorieCombo.getValue();
        if (selected != null) {
            produitTable.setItems(FXCollections.observableArrayList(produitService.rechercherParCategorie(selected.getId())));
        }
    }

    @FXML
    private void handleAddProduit() {
        showProduitDialog(null);
    }

    private void setupProduitActions() {
        prodActionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("Supprimer");
            private final Button editBtn = new Button("Modifier");
            private final HBox container = new HBox(10, editBtn, deleteBtn);

            {
                deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                editBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");

                deleteBtn.setOnAction(event -> {
                    Produit p = getTableView().getItems().get(getIndex());
                    produitService.supprimer(p.getId());
                    loadProduits();
                });

                editBtn.setOnAction(event -> {
                    Produit p = getTableView().getItems().get(getIndex());
                    showProduitDialog(p);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : container);
            }
        });
    }

    private void showProduitDialog(Produit existing) {
        boolean isEdit = existing != null;
        Dialog<Produit> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Modifier Produit" : "Ajouter Produit");

        ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField name = new TextField();
        name.setPromptText("Nom");
        TextArea desc = new TextArea();
        desc.setPromptText("Description");
        desc.setPrefRowCount(3);
        TextField price = new TextField();
        price.setPromptText("Prix");
        TextField stock = new TextField();
        stock.setPromptText("Stock");
        TextField image = new TextField();
        image.setPromptText("URL Image (ex: assets/images/...)");
        ComboBox<Categorie> catCombo = new ComboBox<>(FXCollections.observableArrayList(categorieService.afficherAll()));

        grid.add(new Label("Nom:"), 0, 0);
        grid.add(name, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(desc, 1, 1);
        grid.add(new Label("Prix:"), 0, 2);
        grid.add(price, 1, 2);
        grid.add(new Label("Stock:"), 0, 3);
        grid.add(stock, 1, 3);
        grid.add(new Label("Image URL:"), 0, 4);
        grid.add(image, 1, 4);
        grid.add(new Label("Catégorie:"), 0, 5);
        grid.add(catCombo, 1, 5);

        if (isEdit) {
            name.setText(existing.getName());
            desc.setText(existing.getDescription());
            price.setText(String.valueOf(existing.getPrice()));
            stock.setText(String.valueOf(existing.getStock()));
            image.setText(existing.getImage());
            for (Categorie c : catCombo.getItems()) {
                if (c.getId() == existing.getCategoryId()) {
                    catCombo.setValue(c);
                    break;
                }
            }
        }

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                String errorMsg = "";
                String prodName = name.getText().trim();
                String prodDesc = desc.getText().trim();
                String prodPriceStr = price.getText().trim();
                String prodStockStr = stock.getText().trim();
                Categorie selectedCat = catCombo.getValue();

                if (prodName.length() < 3) errorMsg += "- Le nom doit faire au moins 3 caractères.\n";
                if (prodDesc.isEmpty()) errorMsg += "- La description est obligatoire.\n";
                if (selectedCat == null) errorMsg += "- Veuillez choisir une catégorie.\n";

                double pValue = -1;
                try {
                    pValue = Double.parseDouble(prodPriceStr);
                    if (pValue <= 0) errorMsg += "- Le prix doit être supérieur à 0.\n";
                } catch (NumberFormatException e) {
                    errorMsg += "- Le prix doit être un nombre valide.\n";
                }

                int sValue = -1;
                try {
                    sValue = Integer.parseInt(prodStockStr);
                    if (sValue < 0) errorMsg += "- Le stock ne peut pas être négatif.\n";
                } catch (NumberFormatException e) {
                    errorMsg += "- La quantité doit être un nombre entier.\n";
                }

                if (!errorMsg.isEmpty()) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Erreur de saisie");
                    alert.setHeaderText("Veuillez corriger les erreurs suivantes :");
                    alert.setContentText(errorMsg);
                    alert.showAndWait();
                    return null;
                }

                Produit p = isEdit ? existing : new Produit();
                p.setName(prodName);
                p.setDescription(prodDesc);
                p.setPrice(pValue);
                p.setStock(sValue);
                p.setImage(image.getText().trim());
                p.setCategoryId(selectedCat.getId());
                return p;
            }
            return null;
        });

        Optional<Produit> result = dialog.showAndWait();
        result.ifPresent(p -> {
            if (isEdit) {
                produitService.modifier(p);
            } else {
                produitService.ajouter(p);
            }
            loadProduits();
        });
    }
}
