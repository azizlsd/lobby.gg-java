package org.example.controller;

import java.io.File;
import java.util.List;
import java.util.Optional;

import org.example.model.Categorie;
import org.example.model.Produit;
import org.example.model.User;
import org.example.service.CategorieService;
import org.example.service.ProduitService;

import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;

public class ClientMarketplaceController {

    @FXML private TableView<Produit> produitTable;
    @FXML private TableColumn<Produit, String> prodImageCol;
    @FXML private TableColumn<Produit, String> prodNomCol, prodDescCol, prodCategorieCol;
    @FXML private TableColumn<Produit, Double> prodPrixCol;
    @FXML private TableColumn<Produit, Integer> prodStockCol;
    @FXML private TableColumn<Produit, Void> prodActionsCol;
    @FXML private TextField searchField;

    private final ProduitService produitService = new ProduitService();
    private final CategorieService categorieService = new CategorieService();
    private User currentUser;
    private FilteredList<Produit> filteredData;

    @FXML
    public void initialize() {
        setupTableColumns();
        setupActions();
    }

    private void setupTableColumns() {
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

        // Column Price with Currency
        prodPrixCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        prodPrixCol.setCellFactory(param -> new TableCell<>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f TND", price));
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #2d3436;");
                }
            }
        });

        // Column Stock with Badges
        prodStockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
        prodStockCol.setCellFactory(param -> new TableCell<>() {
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

        // Category with Badge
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

    public void setUser(User user) {
        this.currentUser = user;
        loadMyProducts();
    }

    @FXML
    private void loadMyProducts() {
        if (currentUser != null) {
            List<Produit> myProducts = produitService.rechercherParVendeur(currentUser.getId());
            filteredData = new FilteredList<>(FXCollections.observableArrayList(myProducts), p -> true);
            
            // Search logic
            searchField.textProperty().addListener((observable, oldValue, newValue) -> {
                filteredData.setPredicate(produit -> {
                    if (newValue == null || newValue.isEmpty()) return true;
                    String lowerCaseFilter = newValue.toLowerCase();
                    if (produit.getName().toLowerCase().contains(lowerCaseFilter)) return true;
                    if (produit.getDescription().toLowerCase().contains(lowerCaseFilter)) return true;
                    return false;
                });
            });
            
            produitTable.setItems(filteredData);
        }
    }

    @FXML
    private void handleAddProduit() {
        showProduitDialog(null);
    }

    private void setupActions() {
        prodActionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("Retirer");
            private final Button editBtn = new Button("Modifier");
            private final HBox container = new HBox(10, editBtn, deleteBtn);

            {
                deleteBtn.setStyle("-fx-background-color: #ff7675; -fx-text-fill: white; -fx-background-radius: 5;");
                editBtn.setStyle("-fx-background-color: #74b9ff; -fx-text-fill: white; -fx-background-radius: 5;");

                deleteBtn.setOnAction(event -> {
                    Produit p = getTableView().getItems().get(getIndex());
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle("Confirmation de retrait");
                    alert.setHeaderText("Voulez-vous retirer ce produit de la vente ?");
                    alert.setContentText(p.getName());
                    
                    if (alert.showAndWait().get() == ButtonType.OK) {
                        produitService.supprimer(p.getId());
                        loadMyProducts();
                    }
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
        dialog.setTitle(isEdit ? "Modifier le produit" : "Nouveau produit à vendre");
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        ButtonType saveButtonType = new ButtonType(isEdit ? "Enregistrer" : "Mettre en ligne", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20, 20, 10, 10));

        TextField name = new TextField();
        name.setPromptText("Ex: Souris Gamer RGB");
        name.setPrefWidth(300);
        
        TextArea desc = new TextArea();
        desc.setPromptText("Décrivez l'état et les caractéristiques de votre produit...");
        desc.setPrefRowCount(4);
        desc.setWrapText(true);
        
        TextField price = new TextField();
        price.setPromptText("Prix en TND");
        
        TextField stock = new TextField();
        stock.setPromptText("Quantité disponible");
        
        TextField image = new TextField();
        image.setPromptText("Lien vers l'image (URL ou local)");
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

        grid.add(new Label("Nom du produit :"), 0, 0);
        grid.add(name, 1, 0);
        grid.add(new Label("Description :"), 0, 1);
        grid.add(desc, 1, 1);
        grid.add(new Label("Prix (TND) :"), 0, 2);
        grid.add(price, 1, 2);
        grid.add(new Label("Quantité :"), 0, 3);
        grid.add(stock, 1, 3);
        grid.add(new Label("Image (URL) :"), 0, 4);
        grid.add(imageBox, 1, 4);
        grid.add(new Label("Catégorie :"), 0, 5);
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
                p.setSellerId(currentUser.getId());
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
            loadMyProducts();
        });
    }
}
