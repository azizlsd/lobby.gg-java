package org.example.controller;

import java.io.File;
import java.util.List;
import java.util.Optional;

import org.example.model.Categorie;
import org.example.model.Produit;
import org.example.service.CategorieService;
import org.example.service.ProduitService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;

public class MarketplaceManagementController {

    // --- FXML Produits ---
    @FXML private TableView<Produit> produitTable;
    @FXML private TableColumn<Produit, String> prodImageCol;
    @FXML private TableColumn<Produit, String> prodNomCol, prodDescCol, prodCategorieCol;
    @FXML private TableColumn<Produit, Double> prodPrixCol;
    @FXML private TableColumn<Produit, Integer> prodQuantiteCol;
    @FXML private TableColumn<Produit, Void> prodActionsCol;
    @FXML private ComboBox<Categorie> filterCategorieCombo;
    @FXML private TextField searchProduitField;

    private final CategorieService categorieService = new CategorieService();
    private final ProduitService produitService = new ProduitService();
    private org.example.model.User currentUser;
    private FilteredList<Produit> filteredProduits;

    public void setCurrentUser(org.example.model.User user) {
        this.currentUser = user;
    }

    @FXML
    public void initialize() {
        // Initialisation colonnes Produits
        setupProduitColumns();
        setupProduitActions();

        loadCategories();
        loadProduits();
    }

    private void setupProduitColumns() {
        prodNomCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        prodDescCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        prodCategorieCol.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        prodImageCol.setCellValueFactory(new PropertyValueFactory<>("image"));

        // Column Image
        prodImageCol.setCellFactory(param -> new TableCell<>() {
            private final ImageView imageView = new ImageView();
            {
                imageView.setFitWidth(40);
                imageView.setFitHeight(40);
                imageView.setPreserveRatio(true);
            }
            @Override
            protected void updateItem(String imagePath, boolean empty) {
                super.updateItem(imagePath, empty);
                if (empty || imagePath == null || imagePath.isEmpty()) {
                    setGraphic(null);
                } else {
                    try {
                        Image img = new Image(imagePath, true);
                        imageView.setImage(img);
                        setGraphic(imageView);
                    } catch (Exception e) {
                        setGraphic(null);
                    }
                }
            }
        });

        // Column Price
        prodPrixCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        prodPrixCol.setCellFactory(param -> new TableCell<>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f TND", price));
                    setStyle("-fx-font-weight: bold;");
                }
            }
        });

        // Column Stock
        prodQuantiteCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
        prodQuantiteCol.setCellFactory(param -> new TableCell<>() {
            private final Label badge = new Label();
            @Override
            protected void updateItem(Integer stock, boolean empty) {
                super.updateItem(stock, empty);
                if (empty || stock == null) {
                    setGraphic(null);
                } else {
                    badge.setText(String.valueOf(stock));
                    badge.getStyleClass().removeAll("badge-stock-ok", "badge-stock-low", "badge-stock-out");
                    if (stock <= 0) {
                        badge.setText("Épuisé");
                        badge.getStyleClass().add("badge-stock-out");
                    } else if (stock <= 5) {
                        badge.getStyleClass().add("badge-stock-low");
                    } else {
                        badge.getStyleClass().add("badge-stock-ok");
                    }
                    setGraphic(badge);
                }
            }
        });

        // Category
        prodCategorieCol.setCellFactory(param -> new TableCell<>() {
            private final Label badge = new Label();
            @Override
            protected void updateItem(String category, boolean empty) {
                super.updateItem(category, empty);
                if (empty || category == null) {
                    setGraphic(null);
                } else {
                    badge.setText(category);
                    badge.getStyleClass().add("badge-category");
                    setGraphic(badge);
                }
            }
        });
    }

    private void loadCategories() {
        List<Categorie> categories = categorieService.afficherAll();
        ObservableList<Categorie> obsList = FXCollections.observableArrayList(categories);
        // Mettre à jour le filtre produit
        filterCategorieCombo.setItems(obsList);
    }

    // --- Logique Produits ---
    @FXML
    private void loadProduits() {
        List<Produit> allProduits = produitService.afficherAll();
        filteredProduits = new FilteredList<>(FXCollections.observableArrayList(allProduits), p -> true);
        
        // Search Logic
        searchProduitField.textProperty().addListener((observable, oldValue, newValue) -> {
            applyFilters();
        });
        
        produitTable.setItems(filteredProduits);
    }

    private void applyFilters() {
        String searchText = searchProduitField.getText() == null ? "" : searchProduitField.getText().toLowerCase();
        Categorie selectedCat = filterCategorieCombo.getValue();
        
        filteredProduits.setPredicate(p -> {
            boolean matchesSearch = searchText.isEmpty() || 
                                   p.getName().toLowerCase().contains(searchText) || 
                                   p.getDescription().toLowerCase().contains(searchText);
            
            boolean matchesCat = selectedCat == null || p.getCategoryId() == selectedCat.getId();
            
            return matchesSearch && matchesCat;
        });
    }

    @FXML
    private void handleFilterByCategorie() {
        applyFilters();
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
                deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-background-radius: 15;");
                editBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-background-radius: 15;");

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
        image.setPromptText("URL Image ou chemin local...");
        Button browseBtn = new Button("Parcourir...");
        browseBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Sélectionner une image de produit");
            fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.webp")
            );
            
            // Default directory from user input
            File defaultDir = new File("C:\\Users\\mouji\\Desktop\\marketplace\\public\\assets\\images\\product");
            if (defaultDir.exists() && defaultDir.isDirectory()) {
                fileChooser.setInitialDirectory(defaultDir);
            }
            
            File selectedFile = fileChooser.showOpenDialog(dialog.getOwner());
            if (selectedFile != null) {
                image.setText(selectedFile.toURI().toString());
            }
        });
        HBox imageBox = new HBox(5, image, browseBtn);
        HBox.setHgrow(image, javafx.scene.layout.Priority.ALWAYS);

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
        grid.add(imageBox, 1, 4);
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
                if (!isEdit && currentUser != null) {
                    p.setSellerId(currentUser.getId());
                }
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
