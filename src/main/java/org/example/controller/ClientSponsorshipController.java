package org.example.controller;

import java.time.LocalDateTime;

import org.example.model.Candidature;
import org.example.model.Offer;
import org.example.model.User;
import org.example.service.SponsorService;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class ClientSponsorshipController {

    @FXML private TableView<Offer> offerTable;
    @FXML private TableColumn<Offer, Integer> offerIdCol;
    @FXML private TableColumn<Offer, String> offerTitleCol, offerSponsorCol;
    @FXML private TableColumn<Offer, Double> offerBudgetCol;
    @FXML private TableColumn<Offer, LocalDateTime> offerDateCol;
    @FXML private TableColumn<Offer, Void> offerActionsCol;

    @FXML private TableView<Candidature> candidatureTable;
    @FXML private TableColumn<Candidature, Integer> candIdCol;
    @FXML private TableColumn<Candidature, String> candOfferCol, candStatusCol;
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
        offerSponsorCol.setCellValueFactory(new PropertyValueFactory<>("sponsorName"));
        offerBudgetCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        offerDateCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        setupOfferActions();

        // Table Candidatures
        candIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        candOfferCol.setCellValueFactory(new PropertyValueFactory<>("offerTitle"));
        candStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        candDateCol.setCellValueFactory(new PropertyValueFactory<>("appliedAt"));
        setupCandidatureActions();
    }

    private void loadOffers() {
        offerTable.setItems(FXCollections.observableArrayList(sponsorService.getAllOffers()));
    }

    private void loadCandidatures() {
        if (currentUser != null) {
            candidatureTable.setItems(FXCollections.observableArrayList(sponsorService.getCandidaturesByUser(currentUser.getId())));
        }
    }

    private void setupOfferActions() {
        offerActionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button applyBtn = new Button("Postuler");
            {
                applyBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
                applyBtn.setOnAction(event -> {
                    Offer o = getTableView().getItems().get(getIndex());
                    if (confirmAction("Confirmer votre candidature pour l'offre de : " + o.getNomSociete() + " ?")) {
                        if (sponsorService.applyToOffer(o.getId(), currentUser.getId())) {
                            loadCandidatures();
                        } else {
                            showError("Vous avez déjà postulé à cette offre.");
                        }
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : applyBtn);
            }
        });
    }

    private void setupCandidatureActions() {
        candActionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button cancelBtn = new Button("Annuler");
            {
                cancelBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                cancelBtn.setOnAction(event -> {
                    Candidature c = getTableView().getItems().get(getIndex());
                    if (confirmAction("Annuler cette candidature ?")) {
                        sponsorService.deleteCandidature(c.getId());
                        loadCandidatures();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                Candidature c = getTableView().getItems().get(getIndex());
                if (empty || c == null || !"PENDING".equals(c.getStatus())) {
                    setGraphic(null);
                } else {
                    setGraphic(cancelBtn);
                }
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
