package org.example.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.example.model.Candidature;
import org.example.model.Offer;
import org.example.model.User;
import org.example.service.SponsorService;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

public class SponsorManagementController {

    @FXML private TableView<Offer> offerTable;
    @FXML private TableColumn<Offer, Integer> offerIdCol;
    @FXML private TableColumn<Offer, String> offerTitleCol, offerSponsorCol;
    @FXML private TableColumn<Offer, Double> offerBudgetCol;
    @FXML private TableColumn<Offer, LocalDateTime> offerDateCol;
    @FXML private TableColumn<Offer, Void> offerActionsCol;

    @FXML private TableView<Candidature> candidatureTable;
    @FXML private TableColumn<Candidature, Integer> candIdCol;
    @FXML private TableColumn<Candidature, String> candOfferCol, candUserCol, candStatusCol;
    @FXML private TableColumn<Candidature, LocalDateTime> candDateCol;
    @FXML private TableColumn<Candidature, Void> candActionsCol;

    private final SponsorService sponsorService = new SponsorService();

    @FXML
    public void initialize() {
        // Table Offres
        offerIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        offerTitleCol.setCellValueFactory(new PropertyValueFactory<>("nomSociete"));
        offerBudgetCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        offerDateCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        setupOfferActions();

        // Table Candidatures
        candIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        candOfferCol.setCellValueFactory(new PropertyValueFactory<>("offerTitle"));
        candUserCol.setCellValueFactory(new PropertyValueFactory<>("userName"));
        candStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        candDateCol.setCellValueFactory(new PropertyValueFactory<>("appliedAt"));
        setupCandidatureActions();

        loadOffers();
        loadCandidatures();
    }

    private void loadOffers() {
        offerTable.setItems(FXCollections.observableArrayList(sponsorService.getAllOffers()));
    }

    private void loadCandidatures() {
        candidatureTable.setItems(FXCollections.observableArrayList(sponsorService.getAllCandidatures()));
    }

    @FXML
    private void handleNewOfferAdmin() {
        showOfferDialogAdmin(null);
    }

    private void setupOfferActions() {
        offerActionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Modifier");
            private final Button deleteBtn = new Button("Supprimer");
            private final HBox container = new HBox(10, editBtn, deleteBtn);

            {
                editBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
                deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");

                editBtn.setOnAction(event -> showOfferDialogAdmin(getTableView().getItems().get(getIndex())));
                deleteBtn.setOnAction(event -> {
                    Offer o = getTableView().getItems().get(getIndex());
                    if (confirmAction("Supprimer cette offre et ses candidatures associées ?")) {
                        sponsorService.deleteOffer(o.getId());
                        loadOffers();
                        loadCandidatures();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : container);
            }
        });
    }

    private void showOfferDialogAdmin(Offer existing) {
        boolean isEdit = existing != null;
        Dialog<Offer> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Modifier Offre (Admin)" : "Nouvelle Offre (Admin)");

        ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nomSociete = new TextField(isEdit ? existing.getNomSociete() : "");
        TextArea desc = new TextArea(isEdit ? existing.getDescription() : "");
        TextField amount = new TextField(isEdit ? String.valueOf(existing.getAmount()) : "");
        TextField targetType = new TextField(isEdit ? existing.getTargetType() : "client");
        TextField dossier = new TextField(isEdit ? existing.getDossier() : "");
        
        ComboBox<User> sponsorCombo = new ComboBox<>(FXCollections.observableArrayList(sponsorService.getAllSponsors()));
        sponsorCombo.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(User item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : item.getNom() + " (" + item.getUsername() + ")");
            }
        });
        sponsorCombo.setConverter(new StringConverter<User>() {
            @Override public String toString(User user) { return user == null ? "" : user.getNom(); }
            @Override public User fromString(String s) { return null; }
        });

        grid.add(new Label("Nom Société:"), 0, 0);
        grid.add(nomSociete, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(desc, 1, 1);
        grid.add(new Label("Montant (€):"), 0, 2);
        grid.add(amount, 1, 2);
        grid.add(new Label("Cible:"), 0, 3);
        grid.add(targetType, 1, 3);
        grid.add(new Label("Dossier:"), 0, 4);
        grid.add(dossier, 1, 4);
        grid.add(new Label("Sponsor:"), 0, 5);
        grid.add(sponsorCombo, 1, 5);

        if (isEdit) {
            for (User u : sponsorCombo.getItems()) {
                if (u.getId() == existing.getSponsorId()) {
                    sponsorCombo.setValue(u);
                    break;
                }
            }
        }

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    User selectedSponsor = sponsorCombo.getValue();
                    if (selectedSponsor == null) {
                        showError("Veuillez sélectionner un sponsor.");
                        return null;
                    }
                    Offer o = isEdit ? existing : new Offer();
                    o.setNomSociete(nomSociete.getText());
                    o.setDescription(desc.getText());
                    o.setAmount(Double.parseDouble(amount.getText()));
                    o.setTargetType(targetType.getText());
                    o.setDossier(dossier.getText());
                    o.setSponsorId(selectedSponsor.getId());
                    return o;
                } catch (NumberFormatException e) {
                    showError("Montant invalide");
                    return null;
                }
            }
            return null;
        });

        Optional<Offer> result = dialog.showAndWait();
        result.ifPresent(o -> {
            if (isEdit) sponsorService.updateOffer(o);
            else sponsorService.addOffer(o);
            loadOffers();
        });
    }

    private void setupCandidatureActions() {
        candActionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("Supprimer (Admin)");
            {
                deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                deleteBtn.setOnAction(event -> {
                    Candidature c = getTableView().getItems().get(getIndex());
                    if (confirmAction("Supprimer cette candidature ?")) {
                        sponsorService.deleteCandidature(c.getId());
                        loadCandidatures();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });
    }

    private boolean confirmAction(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        return alert.showAndWait().get() == ButtonType.YES;
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}
