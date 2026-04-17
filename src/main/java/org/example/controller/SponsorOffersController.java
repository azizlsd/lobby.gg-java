package org.example.controller;

import java.time.LocalDateTime;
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

public class SponsorOffersController {

    @FXML private TableView<Offer> offerTable;
    @FXML private TableColumn<Offer, Integer> offerIdCol;
    @FXML private TableColumn<Offer, String> offerTitleCol;
    @FXML private TableColumn<Offer, Double> offerBudgetCol;
    @FXML private TableColumn<Offer, LocalDateTime> offerDateCol;
    @FXML private TableColumn<Offer, Void> offerActionsCol;

    @FXML private TableView<Candidature> candidatureTable;
    @FXML private TableColumn<Candidature, Integer> candIdCol;
    @FXML private TableColumn<Candidature, String> candOfferCol, candUserCol, candStatusCol;
    @FXML private TableColumn<Candidature, LocalDateTime> candDateCol;
    @FXML private TableColumn<Candidature, Void> candActionsCol;

    private final SponsorService sponsorService = new SponsorService();
    private User currentUser;

    public void setCurrentUser(User user) {
        this.currentUser = user;
        loadOffers();
        loadCandidatures();
    }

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
    }

    private void loadOffers() {
        if (currentUser != null) {
            offerTable.setItems(FXCollections.observableArrayList(sponsorService.getOffersBySponsor(currentUser.getId())));
        }
    }

    private void loadCandidatures() {
        if (currentUser != null) {
            candidatureTable.setItems(FXCollections.observableArrayList(sponsorService.getCandidaturesBySponsor(currentUser.getId())));
        }
    }

    @FXML
    private void handleNewOffer() {
        showOfferDialog(null);
    }

    private void setupOfferActions() {
        offerActionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Modifier");
            private final Button deleteBtn = new Button("Supprimer");
            private final HBox container = new HBox(10, editBtn, deleteBtn);

            {
                editBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
                deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");

                editBtn.setOnAction(event -> showOfferDialog(getTableView().getItems().get(getIndex())));
                deleteBtn.setOnAction(event -> {
                    Offer o = getTableView().getItems().get(getIndex());
                    if (confirmAction("Supprimer cette offre ?")) {
                        sponsorService.deleteOffer(o.getId());
                        loadOffers();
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

    private void setupCandidatureActions() {
        candActionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button acceptBtn = new Button("Accepter");
            private final Button rejectBtn = new Button("Refuser");
            private final HBox container = new HBox(10, acceptBtn, rejectBtn);

            {
                acceptBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
                rejectBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white;");

                acceptBtn.setOnAction(event -> {
                    Candidature c = getTableView().getItems().get(getIndex());
                    sponsorService.updateCandidatureStatus(c.getId(), "ACCEPTED");
                    loadCandidatures();
                });

                rejectBtn.setOnAction(event -> {
                    Candidature c = getTableView().getItems().get(getIndex());
                    sponsorService.updateCandidatureStatus(c.getId(), "REJECTED");
                    loadCandidatures();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                Candidature c = getTableView().getItems().get(getIndex());
                if (empty || c == null || !"PENDING".equals(c.getStatus())) {
                    setGraphic(null);
                } else {
                    setGraphic(container);
                }
            }
        });
    }

    private void showOfferDialog(Offer existing) {
        boolean isEdit = existing != null;
        Dialog<Offer> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Modifier Offre" : "Nouvelle Offre");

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

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    Offer o = isEdit ? existing : new Offer();
                    o.setNomSociete(nomSociete.getText());
                    o.setDescription(desc.getText());
                    o.setAmount(Double.parseDouble(amount.getText()));
                    o.setTargetType(targetType.getText());
                    o.setDossier(dossier.getText());
                    o.setSponsorId(currentUser.getId());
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

    private boolean confirmAction(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        return alert.showAndWait().get() == ButtonType.YES;
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}
