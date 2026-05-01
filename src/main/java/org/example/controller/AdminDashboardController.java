package org.example.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import javafx.scene.chart.*;
import javafx.scene.layout.GridPane;

import java.util.List;
import java.util.Map;

import org.example.AuthApplication;
import org.example.model.Tournament;
import org.example.model.TournamentParticipation;
import org.example.service.InvoiceService;
import org.example.service.OrderService;
import org.example.service.TournamentActionResult;
import org.example.service.TournamentService;
import org.example.service.UserService;
import org.example.service.CategorieService;
import org.example.model.User;
import org.example.model.Produit;
import org.example.model.Categorie;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.geometry.Insets;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class AdminDashboardController {

    @FXML private Label adminNameLabel;
    @FXML private Label usersCountLabel;
    @FXML private Label reservationsCountLabel;
    @FXML private Label articlesCountLabel;
    @FXML private StackPane contentStack;
    @FXML private ScrollPane statsView;
    @FXML private VBox newMembersList;
    @FXML private VBox marketSubMenu;
    @FXML private TableView<?> recentOrdersTable;

    @FXML private Button statsBtn, userBtn, blogBtn, marketBtn, sponsorBtn, tournamentBtn;

    private final UserService userService = new UserService();
    private final OrderService orderService = new OrderService();
    private final InvoiceService invoiceService = new InvoiceService();
    private final CategorieService categorieService = new CategorieService();
    private final TournamentService tournamentService = new TournamentService();
    private AuthApplication mainApp;
    private org.example.model.User currentUser;

    @FXML
    private void toggleMarketMenu() {
        boolean isVisible = marketSubMenu.isVisible();
        marketSubMenu.setVisible(!isVisible);
        marketSubMenu.setManaged(!isVisible);
    }

    public void setCurrentUser(org.example.model.User user) {
        this.currentUser = user;
    }

    private void setActiveNav(Button btn) {
        statsBtn.getStyleClass().remove("active");
        userBtn.getStyleClass().remove("active");
        blogBtn.getStyleClass().remove("active");
        marketBtn.getStyleClass().remove("active");
        sponsorBtn.getStyleClass().remove("active");
        tournamentBtn.getStyleClass().remove("active");
        if (btn != null) btn.getStyleClass().add("active");
    }

    @FXML
    public void initialize() {
        loadStats();
        setupNewMembers();
    }

    private void loadStats() {
        Map<String, Integer> stats = userService.getGlobalStats();
        usersCountLabel.setText(String.valueOf(stats.getOrDefault("Utilisateurs", 0)));
        reservationsCountLabel.setText(String.valueOf(stats.getOrDefault("Reservations", 0)));
        
        Map<String, Object> mStats = orderService.getMarketStats();
        articlesCountLabel.setText(String.valueOf(mStats.getOrDefault("total_orders", 0)));
    }

    private void setupNewMembers() {
        // Dummy data for now, similar to screenshot
        addNewMember("sarra", "16 Apr 2026", "admin", "S");
        addNewMember("ammar siwar", "16 Apr 2026", "sponsor", "A");
        addNewMember("chaabani moujib", "25 Feb 2026", "client", "C");
        addNewMember("rezgui hela", "25 Feb 2026", "admin", "R");
        addNewMember("mlika beya", "25 Feb 2026", "client", "M");
    }

    private void addNewMember(String name, String date, String role, String initial) {
        HBox row = new HBox(15);
        row.getStyleClass().add("member-row");
        row.setAlignment(Pos.CENTER_LEFT);

        Label avatar = new Label(initial);
        avatar.getStyleClass().add("member-avatar");

        VBox info = new VBox(2);
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #343a40;");
        Label dateLabel = new Label(date);
        dateLabel.setStyle("-fx-text-fill: #6c757d; -fx-font-size: 11px;");
        info.getChildren().addAll(nameLabel, dateLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label roleBadge = new Label(role);
        roleBadge.getStyleClass().add("member-role-badge");

        row.getChildren().addAll(avatar, info, spacer, roleBadge);
        newMembersList.getChildren().add(row);
    }

    @FXML
    private void showStats() {
        setActiveNav(statsBtn);
        contentStack.getChildren().setAll(statsView);
    }

    @FXML
    private void showMarketStats() {
        Map<String, Object> stats = orderService.getMarketStats();
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: #f8f9fa;");

        VBox box = new VBox(30);
        box.setStyle("-fx-padding: 30; -fx-background-color: #f8f9fa;");
        
        // Header with Refresh button
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Tableau de Bord Marketplace");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2d3436;");
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        Button refreshBtn = new Button("🔄 Actualiser");
        refreshBtn.setStyle("-fx-background-color: #00b894; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        refreshBtn.setOnAction(e -> showMarketStats());
        header.getChildren().addAll(title, headerSpacer, refreshBtn);
        
        // --- 1. Cartes de Métriques Principales ---
        GridPane metricsGrid = new GridPane();
        metricsGrid.setHgap(20);
        metricsGrid.setVgap(20);
        
        metricsGrid.add(createStatCard("Total Produits", stats.get("total_products").toString(), "#0984e3", "📦"), 0, 0);
        metricsGrid.add(createStatCard("Commandes", stats.get("total_orders").toString(), "#00b894", "🛒"), 1, 0);
        metricsGrid.add(createStatCard("Chiffre d'Affaires", String.format("%.2f DT", stats.get("total_sales")), "#6c5ce7", "💰"), 2, 0);
        metricsGrid.add(createStatCard("Retours", stats.get("total_returns").toString(), "#d63031", "🔄"), 3, 0);

        // --- 2. Métriques Secondaires ---
        HBox secondaryMetrics = new HBox(20);
        secondaryMetrics.getChildren().addAll(
            createMiniStatCard("Ventes Aujourd'hui", stats.getOrDefault("sales_today", 0).toString(), "#00cec9"),
            createMiniStatCard("Retours en Attente", stats.getOrDefault("pending_returns", 0).toString(), "#fab1a0"),
            createMiniStatCard("Panier Moyen", calculateAvgOrder(stats), "#fdcb6e")
        );

        // --- 3. Graphiques ---
        HBox chartsBox = new HBox(20);
        chartsBox.setAlignment(Pos.CENTER);

        // BarChart: Ventes par mois
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Mois");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Ventes (DT)");
        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Évolution des Ventes Mensuelles");
        barChart.setPrefHeight(400);
        barChart.setAnimated(true);
        barChart.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-padding: 15; " +
                         "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 5);");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Revenus");
        Map<String, Double> monthly = (Map<String, Double>) stats.get("monthly_sales");
        if (monthly != null && !monthly.isEmpty()) {
            monthly.forEach((m, v) -> series.getData().add(new XYChart.Data<>(m, v)));
        } else {
            barChart.setTitle("Évolution des Ventes (Aucune donnée)");
        }
        barChart.getData().add(series);

        // PieChart: Produits les plus vendus
        PieChart pieChart = new PieChart();
        pieChart.setTitle("Répartition du Top 5 Produits");
        pieChart.setPrefHeight(400);
        pieChart.setLegendVisible(true);
        pieChart.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-padding: 15; " +
                         "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 5);");
        
        List<Map<String, Object>> topProds = (List<Map<String, Object>>) stats.get("top_products");
        if (topProds != null && !topProds.isEmpty()) {
            for (Map<String, Object> p : topProds) {
                pieChart.getData().add(new PieChart.Data((String)p.get("name"), (Integer)p.get("sales")));
            }
        } else {
            pieChart.setTitle("Top 5 Produits (Aucune donnée)");
        }

        chartsBox.getChildren().addAll(barChart, pieChart);
        HBox.setHgrow(barChart, Priority.ALWAYS);
        HBox.setHgrow(pieChart, Priority.ALWAYS);

        box.getChildren().addAll(header, metricsGrid, secondaryMetrics, chartsBox);
        scroll.setContent(box);
        contentStack.getChildren().setAll(scroll);
    }

    private String calculateAvgOrder(Map<String, Object> stats) {
        double totalSales = (double) stats.getOrDefault("total_sales", 0.0);
        int totalOrders = (int) stats.getOrDefault("total_orders", 0);
        if (totalOrders == 0) return "0.00 DT";
        return String.format("%.2f DT", totalSales / totalOrders);
    }

    private HBox createMiniStatCard(String title, String value, String color) {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefWidth(250);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 15; " +
                     "-fx-border-left-color: " + color + "; -fx-border-left-width: 5; " +
                     "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 5, 0, 0, 2);");
        
        VBox info = new VBox(2);
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-text-fill: #636e72; -fx-font-size: 12px;");
        Label valueLbl = new Label(value);
        valueLbl.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2d3436;");
        info.getChildren().addAll(titleLbl, valueLbl);
        
        card.getChildren().add(info);
        return card;
    }

    private VBox createStatCard(String title, String value, String color, String icon) {
        VBox card = new VBox(5);
        card.setPrefWidth(220);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-padding: 20; " +
                     "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        
        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 24px; -fx-text-fill: " + color + ";");
        
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-text-fill: #636e72; -fx-font-size: 14px;");
        
        Label valueLbl = new Label(value);
        valueLbl.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        
        card.getChildren().addAll(iconLbl, titleLbl, valueLbl);
        return card;
    }

    @FXML
    private void showCategories() {
        VBox box = new VBox(20);
        box.setStyle("-fx-padding: 30; -fx-background-color: white;");
        
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Gestion des Catégories");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button addBtn = new Button("+ Ajouter une catégorie");
        addBtn.setStyle("-fx-background-color: #00b894; -fx-text-fill: white; -fx-font-weight: bold;");
        addBtn.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Nouvelle Catégorie");
            dialog.setHeaderText("Ajouter une nouvelle catégorie de produits");
            dialog.setContentText("Nom de la catégorie :");
            dialog.showAndWait().ifPresent(name -> {
                if (!name.trim().isEmpty()) {
                    Categorie c = new Categorie(0, name, "");
                    categorieService.ajouter(c);
                    showCategories();
                }
            });
        });
        header.getChildren().addAll(title, spacer, addBtn);
        
        VBox catList = new VBox(10);
        List<Categorie> categories = categorieService.afficherAll();
        
        if (categories.isEmpty()) {
            catList.getChildren().add(new Label("Aucune catégorie trouvée."));
        } else {
            for (Categorie c : categories) {
                HBox row = new HBox(20);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle("-fx-padding: 15; -fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-radius: 5;");
                
                Label nameLbl = new Label(c.getName());
                nameLbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
                
                Region rowSpacer = new Region();
                HBox.setHgrow(rowSpacer, Priority.ALWAYS);
                
                Button deleteBtn = new Button("Supprimer");
                deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                deleteBtn.setOnAction(e -> {
                    categorieService.supprimer(c.getId());
                    showCategories();
                });
                
                row.getChildren().addAll(nameLbl, rowSpacer, deleteBtn);
                catList.getChildren().add(row);
            }
        }
        
        ScrollPane scroll = new ScrollPane(catList);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: white;");
        
        box.getChildren().addAll(header, scroll);
        contentStack.getChildren().setAll(box);
    }

    @FXML
    private void showOrders() {
        VBox box = new VBox(20);
        box.setStyle("-fx-padding: 30; -fx-background-color: white;");
        
        Label title = new Label("Supervision des Commandes");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        VBox orderList = new VBox(10);
        List<org.example.model.Order> orders = orderService.getAllOrders();
        
        if (orders.isEmpty()) {
            orderList.getChildren().add(new Label("Aucune commande trouvée."));
        } else {
            for (org.example.model.Order o : orders) {
                HBox row = new HBox(20);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle("-fx-padding: 15; -fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-radius: 5;");
                
                VBox info = new VBox(5);
                info.getChildren().addAll(
                    new Label("Commande #" + o.getId()),
                    new Label("Montant : " + String.format("%.2f DT", o.getTotalAmount())),
                    new Label("Date : " + o.getCreatedAt().toString().substring(0, 16)),
                    new Label("Statut : " + o.getStatus())
                );
                
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                
                HBox actions = new HBox(10);
                actions.setAlignment(Pos.CENTER_RIGHT);

                Button invoiceBtn = new Button("📄 FACTURE");
                invoiceBtn.setStyle("-fx-background-color: #0984e3; -fx-text-fill: white; -fx-font-weight: bold;");
                invoiceBtn.setOnAction(e -> {
                    java.util.Optional<User> u = userService.findById(o.getUserId());
                    if (u.isPresent()) {
                        java.util.List<Produit> items = orderService.getOrderItems(o.getId());
                        String path = invoiceService.generateInvoice(u.get(), items, o.getTotalAmount());
                        if (path != null) {
                            java.io.File file = new java.io.File(path);
                            if (file.exists() && mainApp != null) {
                                mainApp.getHostServices().showDocument(file.toURI().toString());
                            }
                        }
                    }
                });

                if ("PENDING".equals(o.getStatus())) {
                    Button completeBtn = new Button("Compléter");
                    completeBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
                    completeBtn.setOnAction(e -> {
                        if (orderService.updateOrderStatus(o.getId(), "COMPLETED")) {
                            showOrders();
                        }
                    });

                    Button cancelBtn = new Button("Annuler");
                    cancelBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                    cancelBtn.setOnAction(e -> {
                        if (orderService.updateOrderStatus(o.getId(), "CANCELLED")) {
                            showOrders();
                        }
                    });
                    actions.getChildren().addAll(invoiceBtn, completeBtn, cancelBtn);
                } else {
                    actions.getChildren().add(invoiceBtn);
                }

                row.getChildren().addAll(info, spacer, actions);
                orderList.getChildren().add(row);
            }
        }
        
        ScrollPane scroll = new ScrollPane(orderList);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: white;");
        
        box.getChildren().addAll(title, scroll);
        contentStack.getChildren().setAll(box);
    }

    @FXML
    private void showReturns() {
        VBox box = new VBox(20);
        box.setStyle("-fx-padding: 30; -fx-background-color: white;");
        
        Label title = new Label("Gestion des Retours");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        VBox returnList = new VBox(10);
        java.util.List<org.example.model.ReturnRequest> returns = orderService.getAllReturns();
        
        if (returns.isEmpty()) {
            returnList.getChildren().add(new Label("Aucune demande de retour."));
        } else {
            for (org.example.model.ReturnRequest r : returns) {
                HBox row = new HBox(20);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle("-fx-padding: 15; -fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-radius: 5;");
                
                VBox info = new VBox(5);
                info.getChildren().addAll(
                    new Label("Retour #" + r.getId() + " - Commande #" + r.getOrderId()),
                    new Label("Raison : " + r.getReason()),
                    new Label("Date : " + r.getCreatedAt().toString().substring(0, 16)),
                    new Label("Statut : " + r.getStatus())
                );
                
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                
                HBox actions = new HBox(10);
                actions.setAlignment(Pos.CENTER_RIGHT);

                Button invoiceBtn = new Button("📄 FACTURE");
                invoiceBtn.setStyle("-fx-background-color: #0984e3; -fx-text-fill: white; -fx-font-weight: bold;");
                invoiceBtn.setOnAction(e -> {
                    org.example.model.Order o = orderService.getOrderById(r.getOrderId());
                    if (o != null) {
                        java.util.Optional<User> u = userService.findById(o.getUserId());
                        if (u.isPresent()) {
                            java.util.List<Produit> items = orderService.getOrderItems(o.getId());
                            String path = invoiceService.generateInvoice(u.get(), items, o.getTotalAmount());
                            if (path != null) {
                                java.io.File file = new java.io.File(path);
                                if (file.exists() && mainApp != null) {
                                    mainApp.getHostServices().showDocument(file.toURI().toString());
                                }
                            }
                        }
                    }
                });

                Button approveBtn = new Button("Approuver");
                approveBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
                approveBtn.setOnAction(e -> {
                    if (orderService.updateReturnStatus(r.getId(), "APPROVED")) {
                        showReturns();
                    }
                });

                Button rejectBtn = new Button("Rejeter");
                rejectBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                rejectBtn.setOnAction(e -> {
                    if (orderService.updateReturnStatus(r.getId(), "REJECTED")) {
                        showReturns();
                    }
                });

                if ("PENDING".equals(r.getStatus())) {
                    actions.getChildren().addAll(invoiceBtn, approveBtn, rejectBtn);
                } else {
                    actions.getChildren().add(invoiceBtn);
                }

                row.getChildren().addAll(info, spacer, actions);
                
                returnList.getChildren().add(row);
            }
        }
        
        ScrollPane scroll = new ScrollPane(returnList);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: white;");
        
        box.getChildren().addAll(title, scroll);
        contentStack.getChildren().setAll(box);
    }

    @FXML
    private void showTournamentManagement() {
        setActiveNav(tournamentBtn);
        tournamentService.syncAllTournamentCounts();

        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: white;");

        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: white;");

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Tournament Management");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button createBtn = new Button("+ Create Tournament");
        createBtn.setStyle("-fx-background-color: #00b894; -fx-text-fill: white; -fx-font-weight: bold;");
        createBtn.setOnAction(e -> openTournamentForm(null));
        header.getChildren().addAll(title, spacer, createBtn);

        VBox list = new VBox(12);
        List<Tournament> tournaments = tournamentService.getAllTournaments();
        if (tournaments.isEmpty()) {
            list.getChildren().add(new Label("No tournaments found."));
        } else {
            for (Tournament tournament : tournaments) {
                list.getChildren().add(createTournamentAdminCard(tournament));
            }
        }

        root.getChildren().addAll(header, list);
        scroll.setContent(root);
        contentStack.getChildren().setAll(scroll);
    }

    private VBox createTournamentAdminCard(Tournament tournament) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 16;");

        HBox top = new HBox(12);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox info = new VBox(4);
        Label name = new Label(tournament.getTitle() + " • " + tournament.getGame());
        name.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label meta = new Label("Status: " + tournament.getStatus() + " | Players: " + tournament.getCurrentPlayers() + "/" + tournament.getMaxPlayers()
                + " | Start: " + (tournament.getStartDate() != null ? tournament.getStartDate().toString().replace('T', ' ') : "TBD"));
        meta.setStyle("-fx-text-fill: #636e72;");
        info.getChildren().addAll(name, meta);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox actions = new HBox(8);
        Button participantsBtn = new Button("Participants");
        participantsBtn.setOnAction(e -> showParticipantsDialog(tournament));
        Button editBtn = new Button("Edit");
        editBtn.setOnAction(e -> openTournamentForm(tournament));
        Button startBtn = new Button("Start");
        startBtn.setDisable("ONGOING".equals(tournament.getStatus()) || "FINISHED".equals(tournament.getStatus()));
        startBtn.setOnAction(e -> handleAdminTournamentAction(tournamentService.startTournament(tournament.getId())));
        Button finishBtn = new Button("Finish");
        finishBtn.setDisable("FINISHED".equals(tournament.getStatus()));
        finishBtn.setOnAction(e -> handleAdminTournamentAction(tournamentService.finishTournament(tournament.getId())));
        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        deleteBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Delete tournament and all participants?", ButtonType.YES, ButtonType.NO);
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.YES) {
                    handleAdminTournamentAction(tournamentService.deleteTournament(tournament.getId()));
                }
            });
        });
        actions.getChildren().addAll(participantsBtn, editBtn, startBtn, finishBtn, deleteBtn);

        top.getChildren().addAll(info, spacer, actions);

        Label description = new Label(tournament.getDescription() == null || tournament.getDescription().isBlank()
                ? "No description."
                : tournament.getDescription());
        description.setWrapText(true);
        card.getChildren().addAll(top, description);
        return card;
    }

    private void openTournamentForm(Tournament existing) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Create Tournament" : "Edit Tournament");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField(existing != null ? existing.getTitle() : "");
        TextField gameField = new TextField(existing != null ? existing.getGame() : "");
        TextArea descriptionArea = new TextArea(existing != null ? existing.getDescription() : "");
        descriptionArea.setPrefRowCount(4);
        TextField maxPlayersField = new TextField(existing != null ? String.valueOf(existing.getMaxPlayers()) : "16");
        TextField startField = new TextField(existing != null && existing.getStartDate() != null ? existing.getStartDate().toString().replace('T', ' ') : "2026-05-10 18:00");
        DatePicker endDatePicker = new DatePicker(existing != null ? existing.getEndDate() : LocalDate.now().plusDays(7));
        ComboBox<String> modeBox = new ComboBox<>();
        modeBox.getItems().addAll("solo", "duo", "squad", "team");
        modeBox.setValue(existing != null && existing.getMode() != null ? existing.getMode() : "solo");
        TextField feeField = new TextField(existing != null && existing.getEntryFee() != null ? existing.getEntryFee().toPlainString() : "0");

        grid.add(new Label("Title"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Game"), 0, 1);
        grid.add(gameField, 1, 1);
        grid.add(new Label("Description"), 0, 2);
        grid.add(descriptionArea, 1, 2);
        grid.add(new Label("Max players"), 0, 3);
        grid.add(maxPlayersField, 1, 3);
        grid.add(new Label("Start (YYYY-MM-DD HH:MM)"), 0, 4);
        grid.add(startField, 1, 4);
        grid.add(new Label("End date"), 0, 5);
        grid.add(endDatePicker, 1, 5);
        grid.add(new Label("Mode"), 0, 6);
        grid.add(modeBox, 1, 6);
        grid.add(new Label("Entry fee"), 0, 7);
        grid.add(feeField, 1, 7);

        dialog.getDialogPane().setContent(grid);
        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    Tournament tournament = new Tournament();
                    if (existing != null) {
                        tournament.setId(existing.getId());
                    }
                    tournament.setTitle(titleField.getText().trim());
                    tournament.setGame(gameField.getText().trim());
                    tournament.setDescription(descriptionArea.getText().trim());
                    tournament.setMaxPlayers(Integer.parseInt(maxPlayersField.getText().trim()));
                    tournament.setStartDate(LocalDateTime.parse(startField.getText().trim().replace(" ", "T")));
                    tournament.setEndDate(endDatePicker.getValue());
                    tournament.setMode(modeBox.getValue());
                    tournament.setEntryFee(new java.math.BigDecimal(feeField.getText().trim()));

                    TournamentActionResult result = existing == null
                            ? tournamentService.createTournament(tournament)
                            : tournamentService.updateTournament(tournament);
                    handleAdminTournamentAction(result);
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, "Invalid tournament form: " + ex.getMessage()).show();
                }
            }
        });
    }

    private void showParticipantsDialog(Tournament tournament) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Participants - " + tournament.getTitle());
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        VBox root = new VBox(12);
        root.setPadding(new Insets(18));
        root.setPrefWidth(520);

        List<TournamentParticipation> participants = tournamentService.getParticipants(tournament.getId());
        if (participants.isEmpty()) {
            root.getChildren().add(new Label("No participants yet."));
        } else {
            for (TournamentParticipation participant : participants) {
                HBox row = new HBox(12);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 10; -fx-background-radius: 8;");

                VBox info = new VBox(3);
                Label name = new Label(participant.getDisplayName());
                name.setStyle("-fx-font-weight: bold;");
                Label meta = new Label(participant.getUsername() + " • " + participant.getStatus()
                        + " • " + (participant.getRegistrationDate() != null ? participant.getRegistrationDate().toString().replace('T', ' ') : ""));
                meta.setStyle("-fx-text-fill: #636e72; -fx-font-size: 11px;");
                info.getChildren().addAll(name, meta);

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                Button removeBtn = new Button("Remove");
                removeBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                removeBtn.setOnAction(e -> {
                    TournamentActionResult result = tournamentService.removeParticipationAsAdmin(tournament.getId(), participant.getUserId());
                    new Alert(result.isSuccess() ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR, result.getMessage()).show();
                    dialog.close();
                    if (result.isSuccess()) {
                        showTournamentManagement();
                        showParticipantsDialog(tournamentService.getTournamentById(tournament.getId()).orElse(tournament));
                    }
                });

                row.getChildren().addAll(info, spacer, removeBtn);
                root.getChildren().add(row);
            }
        }

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        dialog.getDialogPane().setContent(scrollPane);
        dialog.show();
    }

    private void handleAdminTournamentAction(TournamentActionResult result) {
        new Alert(result.isSuccess() ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR, result.getMessage()).show();
        if (result.isSuccess()) {
            showTournamentManagement();
        }
    }

    @FXML
    private void showComments() {
        // Navigate to comments view
    }

    @FXML
    private void showUserManagement() {
        setActiveNav(userBtn);
        loadView("/fxml/UserManagement.fxml", userBtn);
    }

    @FXML
    private void showBlogManagement() {
        setActiveNav(blogBtn);
        loadView("/fxml/BlogManagement.fxml", blogBtn);
    }

    @FXML
    private void showMarketplaceManagement() {
        setActiveNav(marketBtn);
        loadView("/fxml/MarketplaceManagement.fxml", marketBtn);
    }

    @FXML
    private void showSponsorManagement() {
        setActiveNav(sponsorBtn);
        loadView("/fxml/SponsorManagement.fxml", sponsorBtn);
    }

    @FXML
    private void showGoldManagement() {
        // Use a generic button if needed or specific logic
        loadView("/fxml/GoldManagement.fxml", null);
    }

    private void loadView(String fxmlPath, Button activeBtn) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node view = loader.load();
            
            Object controller = loader.getController();
            if (controller instanceof MarketplaceManagementController) {
                ((MarketplaceManagementController) controller).setCurrentUser(currentUser);
            }
            
            setActiveView(view, activeBtn);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setActiveView(Node view, Button activeBtn) {
        contentStack.getChildren().setAll(view);
        // Navigation visual update already handled in specific show methods
    }

    @FXML
    private void handleLogout() {
        if (mainApp != null) {
            mainApp.logout();
        }
    }

    public void setMainApp(AuthApplication mainApp) {
        this.mainApp = mainApp;
    }

    public void setAdminName(String name) {
        adminNameLabel.setText(name);
    }
}
