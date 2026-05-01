package org.example;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.example.controller.AdminDashboardController;
import org.example.database.MySqlConnection;
import org.example.model.Comment;
import org.example.model.Gold;
import org.example.model.GoldOperation;
import org.example.model.Post;
import org.example.model.Produit;
import org.example.model.Tournament;
import org.example.model.TournamentParticipation;
import org.example.model.User;
import org.example.service.AIService;
import org.example.service.BlogService;
import org.example.service.CategorieService;
import org.example.service.GoldOperationService;
import org.example.service.GoldService;
import org.example.service.InvoiceService;
import org.example.service.MessageService;
import org.example.service.OrderService;
import org.example.service.StripeService;
import org.example.service.TournamentActionResult;
import org.example.service.TournamentChatbotService;
import org.example.service.TournamentFilterService;
import org.example.service.TournamentPdfExportService;
import org.example.service.TournamentService;
import org.example.service.TwitterService;
import org.example.service.BadWordsService;
import org.example.service.ParticipantFilterService;
import org.example.service.PasswordUtils;
import org.example.service.ProduitService;
import org.example.service.UserService;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import netscape.javascript.JSObject;
import javax.sound.sampled.*;
import java.io.*;
import java.util.Base64;

public class AuthApplication extends Application {
    private static final String LOGIN = "LOGIN";
    private static final String SIGNUP = "SIGNUP";

    private final UserService userService = new UserService();
    private final GoldService goldService = new GoldService();
    private final GoldOperationService goldOpService = new GoldOperationService();
    private final BlogService blogService = new BlogService();
    private final ProduitService produitService = new ProduitService();
    private final CategorieService categorieService = new CategorieService();
    private final OrderService orderService = new OrderService();
    private final InvoiceService invoiceService = new InvoiceService();
    private final AIService aiService = new AIService();
    private final MessageService messageService = new MessageService();
    private final StripeService stripeService = new StripeService();
    private final TwitterService twitterService = new TwitterService();
    private final BadWordsService badWordsService = new BadWordsService();
    private final TournamentService tournamentService = new TournamentService();
    private final TournamentChatbotService tournamentChatbotService = new TournamentChatbotService();
    private final TournamentFilterService tournamentFilterService = new TournamentFilterService();
    private final ParticipantFilterService participantFilterService = new ParticipantFilterService();
    private final TournamentPdfExportService tournamentPdfExportService = new TournamentPdfExportService();
    
    private final List<Produit> cart = new ArrayList<>();
    private final Map<String, Button> navigationButtons = new LinkedHashMap<>();

    private Scene scene;
    private Stage primaryStage;
    private User currentUser;

    private Node loginForm;
    private Node signupForm;
    private Button loginTabButton;
    private Button signupTabButton;

    private TextField loginEmailField;
    private PasswordField loginPasswordField;
    private Label loginMessageLabel;

    private TextField signupNameField;
    private TextField signupPrenomField;
    private TextField signupUsernameField;
    private TextField signupEmailField;
    private TextField signupTelephoneField;
    private DatePicker signupDateNaissancePicker;
    private ComboBox<String> signupRoleComboBox;
    private TextArea signupBioArea;
    private PasswordField signupPasswordField;
    private PasswordField signupConfirmPasswordField;
    private Label signupMessageLabel;
    private Button loginButton;
    private Button signupButton;

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Z])(?=.*\\d).{8,}$");

    private BorderPane dashboardRoot;
    private VBox sectionCards;
    private Label notificationBadge;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        primaryStage = stage;

        // Lancer la migration de la base de données
        MySqlConnection.migrate();

        scene = new Scene(createAuthRoot(), 1240, 760);
        scene.getStylesheets().add(getClass().getResource("/styles/auth.css").toExternalForm());

        stage.setTitle("Violet Auth Desktop");
        stage.setMinWidth(1080);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.show();

        showMode(LOGIN);
        if (!MySqlConnection.testConnection()) {
            updateMessage(loginMessageLabel, "Connexion MySQL indisponible. Verifie phpMyAdmin et les parametres JDBC.", false);
        }
    }

    private BorderPane createAuthRoot() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root");
        root.setLeft(createBrandPanel());
        root.setCenter(createAuthPanel());
        return root;
    }

    private VBox createBrandPanel() {
        Label badge = new Label("Desktop App");
        badge.getStyleClass().add("badge");

        Label title = new Label("Bienvenue dans votre espace securise");
        title.getStyleClass().add("brand-title");
        title.setWrapText(true);

        Label subtitle = new Label(
                "Connecte un compte existant de la base first_project et arrive directement sur un espace desktop violet et blanc."
        );
        subtitle.getStyleClass().add("brand-subtitle");
        subtitle.setWrapText(true);

        VBox featureCard = new VBox(14,
                createFeature("Connexion base reelle", "Login et signup branches sur la table user de MySQL."),
                createFeature("Navigation fluide", "Sidebar avec Home, Profile, Sponsoring, Tournoit, Marketplace et Bloging."),
                createFeature("Interface evolutive", "Base JavaFX prete pour les futures pages metier.")
        );
        featureCard.getStyleClass().add("feature-card");

        VBox brandPanel = new VBox(26, badge, title, subtitle, featureCard);
        brandPanel.getStyleClass().add("brand-panel");
        brandPanel.setAlignment(Pos.CENTER_LEFT);
        return brandPanel;
    }

    private VBox createFeature(String title, String description) {
        Label dot = new Label("•");
        dot.getStyleClass().add("feature-dot");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("feature-title");

        Label descriptionLabel = new Label(description);
        descriptionLabel.getStyleClass().add("feature-description");
        descriptionLabel.setWrapText(true);

        VBox textBox = new VBox(4, titleLabel, descriptionLabel);
        HBox row = new HBox(12, dot, textBox);
        row.setAlignment(Pos.TOP_LEFT);
        return new VBox(row);
    }

    private StackPane createAuthPanel() {
        Label title = new Label("Authentification");
        title.getStyleClass().add("panel-title");

        Label subtitle = new Label("Connectez-vous avec un compte existant ou creez un nouveau compte.");
        subtitle.getStyleClass().add("panel-subtitle");

        loginTabButton = new Button("Login");
        signupTabButton = new Button("Sign Up");
        loginTabButton.getStyleClass().add("toggle-button");
        signupTabButton.getStyleClass().add("toggle-button");
        loginTabButton.setOnAction(event -> showMode(LOGIN));
        signupTabButton.setOnAction(event -> showMode(SIGNUP));

        HBox switcher = new HBox(12, loginTabButton, signupTabButton);
        switcher.getStyleClass().add("switcher");

        loginForm = createLoginForm();
        signupForm = createSignupForm();

        StackPane formsContainer = new StackPane(loginForm, signupForm);
        formsContainer.getStyleClass().add("forms-container");

        VBox card = new VBox(22, title, subtitle, switcher, formsContainer);
        card.getStyleClass().add("auth-card");
        card.setAlignment(Pos.TOP_LEFT);
        card.setMaxWidth(490);

        VBox wrapper = new VBox(card);
        wrapper.getStyleClass().add("auth-panel");
        wrapper.setAlignment(Pos.CENTER);
        VBox.setVgrow(card, Priority.NEVER);
        return new StackPane(wrapper);
    }

    private VBox createLoginForm() {
        loginEmailField = createTextField("Adresse email");
        loginPasswordField = createPasswordField("Mot de passe");

        Label hint = new Label("Utilise un compte deja existant dans la table user.");
        hint.getStyleClass().add("helper-text");
        hint.setWrapText(true);

        loginButton = new Button("Se connecter");
        loginButton.getStyleClass().add("primary-button");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setOnAction(event -> handleLogin());

        // Binding pour desactiver le bouton si vide
        loginButton.disableProperty().bind(
                Bindings.createBooleanBinding(
                        () -> loginEmailField.getText().trim().isEmpty() || loginPasswordField.getText().isEmpty(),
                        loginEmailField.textProperty(),
                        loginPasswordField.textProperty()
                )
        );

        loginMessageLabel = createStatusLabel();

        Label footerText = new Label("Pas encore de compte ?");
        footerText.getStyleClass().add("footer-text");

        Hyperlink goSignup = new Hyperlink("Creer un compte");
        goSignup.getStyleClass().add("inline-link");
        goSignup.setOnAction(event -> showMode(SIGNUP));

        HBox footer = new HBox(6, footerText, goSignup);
        footer.setAlignment(Pos.CENTER_LEFT);

        VBox form = new VBox(14,
                createSectionLabel("Login"),
                loginEmailField,
                loginPasswordField,
                hint,
                loginButton,
                loginMessageLabel,
                footer
        );
        form.getStyleClass().add("form-box");
        return form;
    }

    private Node createSignupForm() {
        signupNameField = createTextField("Nom");
        signupPrenomField = createTextField("Prénom");
        signupUsernameField = createTextField("Username");
        signupEmailField = createTextField("Adresse email");
        signupTelephoneField = createTextField("Telephone");
        signupDateNaissancePicker = new DatePicker();
        signupDateNaissancePicker.setPromptText("Date de naissance");
        signupDateNaissancePicker.getStyleClass().add("input-field");
        signupRoleComboBox = new ComboBox<>();
        signupRoleComboBox.getItems().addAll("client", "admin", "sponsor");
        signupRoleComboBox.setValue("client");
        signupRoleComboBox.setPromptText("Role");
        signupRoleComboBox.getStyleClass().add("input-field");
        signupBioArea = new TextArea();
        signupBioArea.setPromptText("Bio");
        signupBioArea.getStyleClass().addAll("input-field", "input-area");
        signupBioArea.setWrapText(true);
        signupBioArea.setPrefRowCount(3);
        signupPasswordField = createPasswordField("Mot de passe");
        signupConfirmPasswordField = createPasswordField("Confirmer le mot de passe");

        signupButton = new Button("Creer un compte");
        signupButton.getStyleClass().add("primary-button");
        signupButton.setMaxWidth(Double.MAX_VALUE);
        signupButton.setOnAction(event -> handleSignup());

        // Binding complexe pour desactiver le bouton d'inscription
        signupButton.disableProperty().bind(
                Bindings.createBooleanBinding(
                        () -> signupNameField.getText().trim().isEmpty() ||
                                signupPrenomField.getText().trim().isEmpty() ||
                                signupUsernameField.getText().trim().isEmpty() ||
                                signupEmailField.getText().trim().isEmpty() ||
                                signupPasswordField.getText().isEmpty() ||
                                signupConfirmPasswordField.getText().isEmpty() ||
                                signupDateNaissancePicker.getValue() == null ||
                                signupRoleComboBox.getValue() == null,
                        signupNameField.textProperty(),
                        signupPrenomField.textProperty(),
                        signupUsernameField.textProperty(),
                        signupEmailField.textProperty(),
                        signupPasswordField.textProperty(),
                        signupConfirmPasswordField.textProperty(),
                        signupDateNaissancePicker.valueProperty(),
                        signupRoleComboBox.valueProperty()
                )
        );

        signupMessageLabel = createStatusLabel();

        Label autoFields = new Label("ID et date de creation sont generes automatiquement par l'application.");
        autoFields.getStyleClass().add("helper-text");
        autoFields.setWrapText(true);

        Label terms = new Label("Tous les autres champs persistants de la table user sont presents dans ce formulaire.");
        terms.getStyleClass().add("muted-text");
        terms.setWrapText(true);

        Label footerText = new Label("Vous avez deja un compte ?");
        footerText.getStyleClass().add("footer-text");

        Hyperlink goLogin = new Hyperlink("Se connecter");
        goLogin.getStyleClass().add("inline-link");
        goLogin.setOnAction(event -> showMode(LOGIN));

        HBox footer = new HBox(6, footerText, goLogin);
        footer.setAlignment(Pos.CENTER_LEFT);

        VBox form = new VBox(14,
                createSectionLabel("Sign Up"),
                signupNameField,
                signupPrenomField,
                signupUsernameField,
                signupEmailField,
                signupTelephoneField,
                signupDateNaissancePicker,
                signupRoleComboBox,
                signupBioArea,
                signupPasswordField,
                signupConfirmPasswordField,
                autoFields,
                signupButton,
                signupMessageLabel,
                terms,
                footer
        );
        form.getStyleClass().add("form-box");

        ScrollPane scrollPane = new ScrollPane(form);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("form-scroll");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return scrollPane;
    }

    private Label createSectionLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-label");
        return label;
    }

    private TextField createTextField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.getStyleClass().add("input-field");
        return field;
    }

    private PasswordField createPasswordField(String prompt) {
        PasswordField field = new PasswordField();
        field.setPromptText(prompt);
        field.getStyleClass().add("input-field");
        return field;
    }

    private Label createStatusLabel() {
        Label label = new Label();
        label.getStyleClass().add("status-label");
        label.setWrapText(true);
        label.setManaged(false);
        label.setVisible(false);
        return label;
    }

    private void handleLogin() {
        clearErrors(loginEmailField, loginPasswordField);
        updateMessage(loginMessageLabel, "", false);

        String email = loginEmailField.getText().trim();
        String password = loginPasswordField.getText();

        if (email.isBlank() || password.isBlank()) {
            markError(loginEmailField, loginPasswordField);
            updateMessage(loginMessageLabel, "Saisis ton email et ton mot de passe.", false);
            return;
        }

        if (!MySqlConnection.testConnection()) {
            updateMessage(loginMessageLabel, "Connexion impossible a MySQL. Verifie le serveur phpMyAdmin.", false);
            return;
        }

        Optional<User> authenticatedUser = userService.authenticate(email, password);
        if (authenticatedUser.isPresent()) {
            currentUser = authenticatedUser.get();
            if ("admin".equals(currentUser.getRole())) {
                showAdminDashboard();
            } else if ("sponsor".equals(currentUser.getRole())) {
                showDashboard("Sponsoring");
            } else {
                showDashboard("Home");
            }
        } else {
            markError(loginEmailField, loginPasswordField);
            updateMessage(loginMessageLabel, "Email ou mot de passe incorrect.", false);
        }
    }

    private void showAdminDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AdminDashboard.fxml"));
            Parent root = loader.load();

            AdminDashboardController controller = loader.getController();
            controller.setAdminName(currentUser.getNom() != null ? currentUser.getNom() : currentUser.getUsername());
            controller.setCurrentUser(currentUser);
            controller.setMainApp(this);

            scene.setRoot(root);
            primaryStage.setTitle("Admin Dashboard - " + (currentUser.getNom() != null ? currentUser.getNom() : currentUser.getUsername()));
            
            // On s'assure que la deconnexion fonctionne
            // (Note: on peut aussi injecter AuthApplication au controller)
        } catch (Exception e) {
            System.err.println("Erreur de chargement du dashboard : " + e.getMessage());
            e.printStackTrace();
            updateMessage(loginMessageLabel, "Erreur lors du chargement du dashboard admin : " + e.getMessage(), false);
        }
    }

    private void handleSignup() {
        clearErrors(signupNameField, signupPrenomField, signupUsernameField, signupEmailField, signupPasswordField, signupConfirmPasswordField);
        updateMessage(signupMessageLabel, "", false);

        String fullName = signupNameField.getText().trim();
        String prenom = signupPrenomField.getText().trim();
        String username = signupUsernameField.getText().trim();
        String email = signupEmailField.getText().trim();
        String telephone = signupTelephoneField.getText().trim();
        LocalDate dateNaissance = signupDateNaissancePicker.getValue();
        String role = signupRoleComboBox.getValue();
        String bio = signupBioArea.getText().trim();
        String password = signupPasswordField.getText();
        String confirmPassword = signupConfirmPasswordField.getText();

        if (fullName.isBlank() || prenom.isBlank() || username.isBlank() || email.isBlank() || role == null || role.isBlank()
                || dateNaissance == null || password.isBlank() || confirmPassword.isBlank()) {
            updateMessage(signupMessageLabel, "Remplis tous les champs obligatoires.", false);
            return;
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            markError(signupEmailField);
            updateMessage(signupMessageLabel, "Adresse email invalide.", false);
            return;
        }

        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            markError(signupPasswordField);
            updateMessage(signupMessageLabel, "Le mot de passe doit contenir au moins 8 caractères, une majuscule et un chiffre.", false);
            return;
        }

        if (!password.equals(confirmPassword)) {
            markError(signupPasswordField, signupConfirmPasswordField);
            updateMessage(signupMessageLabel, "Les mots de passe ne correspondent pas.", false);
            return;
        }

        if (!MySqlConnection.testConnection()) {
            updateMessage(signupMessageLabel, "Connexion impossible a MySQL. Verifie le serveur phpMyAdmin.", false);
            return;
        }

        if (userService.emailExists(email)) {
            markError(signupEmailField);
            updateMessage(signupMessageLabel, "Cet email existe deja dans la base.", false);
            return;
        }

        if (userService.usernameExists(username)) {
            markError(signupUsernameField);
            updateMessage(signupMessageLabel, "Ce username existe deja dans la base.", false);
            return;
        }

        User newUser = userService.buildNewUser(
                fullName,
                prenom,
                username,
                email,
                password,
                role,
                telephone.isBlank() ? null : telephone,
                dateNaissance,
                bio.isBlank() ? null : bio
        );
        if (userService.addUser(newUser)) {
            currentUser = userService.findByEmail(email).orElse(newUser);
            if ("admin".equals(currentUser.getRole())) {
                showAdminDashboard();
            } else {
                showDashboard("Home");
            }
        } else {
            updateMessage(signupMessageLabel, "Creation du compte impossible. Verifie la structure SQL de la table user.", false);
        }
    }

    private void markError(Node... nodes) {
        for (Node node : nodes) {
            node.getStyleClass().add("input-error");
        }
    }

    private void clearErrors(Node... nodes) {
        for (Node node : nodes) {
            node.getStyleClass().remove("input-error");
        }
    }

    private void updateMessage(Label label, String message, boolean success) {
        label.setText(message);
        label.setVisible(!message.isBlank());
        label.setManaged(!message.isBlank());
        label.getStyleClass().removeAll("error-label", "success-label");
        label.getStyleClass().add(success ? "success-label" : "error-label");
    }

    private void showDashboard(String initialSection) {
        VBox root = new VBox();
        root.getStyleClass().add("root");
        
        // Ensure style.css is applied to the dashboard as well
        root.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());
        
        // 1. Navbar
        root.getChildren().add(createNavbar());
        
        // 2. Content Area
        dashboardRoot = new BorderPane();
        dashboardRoot.setCenter(createDashboardContent());
        VBox.setVgrow(dashboardRoot, Priority.ALWAYS);
        root.getChildren().add(dashboardRoot);
        
        // 3. Status Bar (Footer)
        root.getChildren().add(createStatusBar());

        scene.setRoot(root);
        primaryStage.setTitle("LOBBY.GG - " + currentUser.getDisplayName());
        showSection(initialSection);

        // Système de notification globale pour les messages non lus
        startGlobalNotificationPolling();
    }

    private void startGlobalNotificationPolling() {
        PauseTransition globalPolling = new PauseTransition(Duration.seconds(5));
        globalPolling.setOnFinished(ev -> {
            if (currentUser != null) {
                int unread = messageService.getUnreadCount(currentUser.getId());
                Platform.runLater(() -> {
                    if (notificationBadge != null) {
                        if (unread > 0) {
                            notificationBadge.setText(String.valueOf(unread));
                            notificationBadge.setVisible(true);
                        } else {
                            notificationBadge.setVisible(false);
                        }
                    }
                });
            }
            globalPolling.playFromStart();
        });
        globalPolling.play();
    }

    private HBox createNavbar() {
        HBox navbar = new HBox(30);
        navbar.getStyleClass().add("navbar");
        navbar.setAlignment(Pos.CENTER_LEFT);

        // Logo
        Text logoMain = new Text("LOBBY");
        logoMain.getStyleClass().add("logo-text");
        Text logoGG = new Text(".GG");
        logoGG.getStyleClass().addAll("logo-text", "logo-gg");
        TextFlow logo = new TextFlow(logoMain, logoGG);
        logo.setPadding(new Insets(0, 20, 0, 0));

        // User Info
        VBox userInfo = new VBox(2);
        Label userName = new Label(currentUser.getNom().toUpperCase());
        userName.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11px;");
        Label userRole = new Label("JOUEUR (CLIENT)");
        userRole.setStyle("-fx-text-fill: #636e72; -fx-font-size: 9px;");
        userInfo.getChildren().addAll(userName, userRole);

        // Navigation
        HBox navItems = new HBox(5);
        navItems.setAlignment(Pos.CENTER);
        navItems.getChildren().addAll(
                createNavButton("Home"),
                createNavButton("Market"),
                createNavButton("Tournoi"),
                createNavButton("Sponsors"),
                createNavButton("Demandes"),
                createNavButton("Contrats"),
                createNavButton("Community")
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Right side (Account)
        HBox rightSide = new HBox(15);
        rightSide.setAlignment(Pos.CENTER_RIGHT);
        
        Button micBtn = new Button("🎤");
        micBtn.getStyleClass().add("nav-item");
        
        StackPane accountContainer = new StackPane();
        HBox accountBox = new HBox(8);
        accountBox.getStyleClass().add("user-nav-box");
        accountBox.setAlignment(Pos.CENTER);
        Label accountLabel = new Label("COMPTE");
        accountLabel.setStyle("-fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold;");
        accountBox.getChildren().addAll(new Label("👤"), accountLabel, new Label("▼"));
        accountBox.setOnMouseClicked(e -> showSection("Profile"));
        accountBox.setCursor(Cursor.HAND);

        notificationBadge = new Label("0");
        notificationBadge.setStyle("-fx-background-color: #ff4757; -fx-text-fill: white; -fx-font-size: 9px; " +
                "-fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 2 5 2 5;");
        notificationBadge.setVisible(false);
        notificationBadge.setMouseTransparent(true);
        StackPane.setAlignment(notificationBadge, Pos.TOP_RIGHT);
        StackPane.setMargin(notificationBadge, new Insets(-5, -5, 0, 0));

        accountContainer.getChildren().addAll(accountBox, notificationBadge);

        rightSide.getChildren().addAll(micBtn, accountContainer);

        navbar.getChildren().addAll(logo, userInfo, navItems, spacer, rightSide);
        return navbar;
    }

    private HBox createStatusBar() {
        HBox statusBar = new HBox(20);
        statusBar.getStyleClass().add("status-bar");
        statusBar.setAlignment(Pos.CENTER_LEFT);

        Label fps = new Label("FPS 60");
        Label app = new Label("@app_home");
        Label memory = new Label("30.0 MiB");
        Label user = new Label("👤 " + currentUser.getEmail());
        
        fps.getStyleClass().add("status-label");
        app.getStyleClass().add("status-label");
        memory.getStyleClass().add("status-label");
        user.getStyleClass().add("status-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        statusBar.getChildren().addAll(fps, app, memory, user, spacer, new Label("⚡ Server 6.4.33"));
        return statusBar;
    }

    private Button createNavButton(String section) {
        Button button = new Button(section.toUpperCase());
        button.getStyleClass().add("nav-item");
        button.setOnAction(event -> {
            if ("MARKET".equals(section.toUpperCase())) {
                showSection("Marketplace");
            } else if ("MESSAGES".equals(section.toUpperCase())) {
                showSection("Inbox");
            } else if ("TOURNOI".equals(section.toUpperCase())) {
                showSection("Tournoit");
            } else if ("COMMUNITY".equals(section.toUpperCase())) {
                showSection("Bloging");
            } else {
                showSection(section);
            }
        });
        navigationButtons.put(section, button);
        return button;
    }

    private ScrollPane createDashboardContent() {
        sectionCards = new VBox(0);
        sectionCards.setAlignment(Pos.TOP_CENTER);

        ScrollPane scrollPane = new ScrollPane(sectionCards);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.getStyleClass().add("content-scroll");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return scrollPane;
    }

    private void showSection(String section) {
        selectNavigation(section);
        sectionCards.getChildren().setAll(buildSectionContent(section));
    }

    private void selectNavigation(String section) {
        navigationButtons.values().forEach(b -> b.getStyleClass().remove("active"));
        
        String key = section;
        if ("Marketplace".equals(section)) key = "Market";
        if ("Tournoit".equals(section)) key = "Tournoi";
        if ("Bloging".equals(section)) key = "Community";
        
        Button button = navigationButtons.get(key);
        if (button != null) {
            button.getStyleClass().add("active");
        }
    }

    private Node[] buildSectionContent(String section) {
        return switch (section) {
            case "Home" -> new Node[]{ createHomeHeroView() };
            case "Profile" -> new Node[]{
                    createHeroCard("Gestion du profil", "Modifiez vos informations personnelles ici."),
                    createProfileForm()
            };
            case "Marketplace" -> new Node[]{
                    createMarketplaceView()
            };
            case "GoldSpace" -> new Node[]{
                    createHeroCard("Mon Espace Gold", "Gérez votre solde et vos transactions récentes."),
                    createGoldSpaceView()
            };
            case "Sponsoring" -> new Node[]{
                    createHeroCard("Espace Sponsoring", "Gérez vos offres de sponsoring et vos candidatures."),
                    createSponsoringView()
            };
            case "Tournoit" -> new Node[]{
                    createTournamentView()
            };
            case "Bloging" -> new Node[]{
                    createBlogingView()
            };
            case "Inbox" -> new Node[]{
                    createHeroCard("Messagerie", "Gérez vos conversations et négociation avec les autres utilisateurs."),
                    createInboxView()
            };
            case "Orders" -> new Node[]{
                    createHeroCard("Mes Commandes", "Consultez votre historique et gérez vos demandes de retour."),
                    createOrdersHistoryView()
            };
            default -> new Node[]{ createHomeHeroView() };
        };
    }

    private Node createHomeHeroView() {
        StackPane heroStack = new StackPane();
        heroStack.getStyleClass().add("hero-container");
        heroStack.setPrefHeight(600);

        VBox overlay = new VBox(25);
        overlay.getStyleClass().add("hero-overlay");
        overlay.setAlignment(Pos.CENTER);

        Label subtitle = new Label("THE NEXT GEN GAMING HUB");
        subtitle.getStyleClass().add("hero-subtitle");

        Text lobby = new Text("LOBBY");
        lobby.getStyleClass().add("hero-main-title");
        Text gg = new Text(".GG");
        gg.getStyleClass().addAll("hero-main-title", "logo-gg");
        TextFlow mainTitle = new TextFlow(lobby, gg);
        mainTitle.setTextAlignment(TextAlignment.CENTER);

        Label description = new Label("Rejoignez l'élite. Participez à des tournois, dominez le marketplace\net trouvez les meilleurs sponsors pour votre carrière gaming.");
        description.getStyleClass().add("hero-description-text");
        description.setWrapText(true);

        HBox actions = new HBox(20);
        actions.setAlignment(Pos.CENTER);
        Button exploreBtn = new Button("EXPLORE MARKET");
        exploreBtn.getStyleClass().add("btn-explore");
        exploreBtn.setOnAction(e -> showSection("Marketplace"));

        Button browseBtn = new Button("BROWSE TOURNEYS");
        browseBtn.getStyleClass().add("btn-browse");
        browseBtn.setOnAction(e -> showSection("Tournoit"));

        actions.getChildren().addAll(exploreBtn, browseBtn);

        overlay.getChildren().addAll(subtitle, mainTitle, description, actions);
        heroStack.getChildren().add(overlay);

        return heroStack;
    }

    private VBox createProfileForm() {
        Optional<Gold> goldOpt = goldService.getGoldByUserId(currentUser.getId());
        double solde = goldOpt.isPresent() ? goldOpt.get().getSolde() : 0.0;

        // Photo de profil
        ImageView profileImageView = new ImageView();
        profileImageView.setFitWidth(100);
        profileImageView.setFitHeight(100);
        profileImageView.setPreserveRatio(true);
        if (currentUser.getPhotoUrl() != null && !currentUser.getPhotoUrl().isEmpty()) {
            try {
                profileImageView.setImage(new Image(new File(currentUser.getPhotoUrl()).toURI().toString()));
            } catch (Exception e) {
                // Image par défaut si erreur
            }
        }

        Button changePhotoBtn = new Button("Changer la photo");
        changePhotoBtn.getStyleClass().add("secondary-button");
        changePhotoBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg")
            );
            File selectedFile = fileChooser.showOpenDialog(primaryStage);
            if (selectedFile != null) {
                currentUser.setPhotoUrl(selectedFile.getAbsolutePath());
                profileImageView.setImage(new Image(selectedFile.toURI().toString()));
            }
        });

        VBox photoBox = new VBox(10, profileImageView, changePhotoBtn);
        photoBox.setAlignment(Pos.CENTER);

        // Bouton Gold (Orange)
        Button goldSpaceBtn = new Button("Mon Espace Gold (" + solde + " G)");
        goldSpaceBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 10;");
        goldSpaceBtn.setMaxWidth(Double.MAX_VALUE);
        goldSpaceBtn.setOnAction(e -> showSection("GoldSpace"));

        TextField nomField = createTextField("Nom complet");
        nomField.setText(currentUser.getNom());
        TextField usernameField = createTextField("Username");
        usernameField.setText(currentUser.getUsername());
        TextField emailField = createTextField("Email");
        emailField.setText(currentUser.getEmail());

        TextField telephoneField = createTextField("Téléphone (8 chiffres)");
        telephoneField.setText(currentUser.getTelephone());

        DatePicker dateNaisPicker = new DatePicker();
        dateNaisPicker.setPromptText("Date de naissance");
        dateNaisPicker.getStyleClass().add("input-field");
        dateNaisPicker.setMaxWidth(Double.MAX_VALUE);
        dateNaisPicker.setValue(currentUser.getDateNaissance());

        PasswordField passField = createPasswordField("Nouveau mot de passe (optionnel)");
        PasswordField confirmPassField = createPasswordField("Confirmer le mot de passe");

        Button updateBtn = new Button("Mettre à jour le profil");
        updateBtn.getStyleClass().add("primary-button");
        updateBtn.setMaxWidth(Double.MAX_VALUE);
        updateBtn.setOnAction(e -> {
            String tel = telephoneField.getText().trim();
            LocalDate birth = dateNaisPicker.getValue();
            String newPass = passField.getText();
            String confirmPass = confirmPassField.getText();

            // Validation Téléphone (8 chiffres)
            if (!tel.matches("\\d{8}")) {
                new Alert(Alert.AlertType.ERROR, "Le téléphone doit contenir exactement 8 chiffres.").show();
                return;
            }

            // Validation Date de naissance (> 18 ans)
            if (birth == null || Period.between(birth, LocalDate.now()).getYears() < 18) {
                new Alert(Alert.AlertType.ERROR, "Vous devez avoir plus de 18 ans.").show();
                return;
            }

            // Validation Mot de passe
            if (!newPass.isEmpty()) {
                if (!PASSWORD_PATTERN.matcher(newPass).matches()) {
                    new Alert(Alert.AlertType.ERROR, "Le mot de passe doit comporter au moins 8 caractères, une majuscule et un chiffre.").show();
                    return;
                }
                if (!newPass.equals(confirmPass)) {
                    new Alert(Alert.AlertType.ERROR, "Les mots de passe ne correspondent pas.").show();
                    return;
                }
                currentUser.setPasswordHash(PasswordUtils.hashPassword(newPass));
            }

            currentUser.setNom(nomField.getText());
            currentUser.setUsername(usernameField.getText());
            currentUser.setEmail(emailField.getText());
            currentUser.setTelephone(tel);
            currentUser.setDateNaissance(birth);

            if (userService.updateProfil(currentUser)) {
                new Alert(Alert.AlertType.INFORMATION, "Profil mis à jour avec succès !").show();
            }
        });

        Button deleteBtn = new Button("Supprimer mon compte");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        deleteBtn.getStyleClass().add("primary-button");
        deleteBtn.setMaxWidth(Double.MAX_VALUE);
        deleteBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer votre compte définitivement ?", ButtonType.YES, ButtonType.NO);
            alert.showAndWait().ifPresent(res -> {
                if (res == ButtonType.YES) {
                    if (userService.deleteUser(currentUser.getId())) {
                        logout();
                    }
                }
            });
        });

        VBox form = new VBox(15, photoBox, goldSpaceBtn, nomField, usernameField, emailField, telephoneField, dateNaisPicker, passField, confirmPassField, updateBtn, deleteBtn);
        form.setPadding(new Insets(20));
        form.setStyle("-fx-background-color: white; -fx-background-radius: 15;");
        
        ScrollPane scrollPane = new ScrollPane(form);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        
        VBox container = new VBox(scrollPane);
        container.setMaxHeight(500);
        return container;
    }

    private VBox createGoldRechargeView() {
        TextField amountField = createTextField("Montant à recharger");
        TextField cardField = createTextField("Numéro de carte (Factice)");

        Button rechargeBtn = new Button("Recharger maintenant");
        rechargeBtn.getStyleClass().add("primary-button");
        rechargeBtn.setOnAction(e -> {
            try {
                double amount = Double.parseDouble(amountField.getText());
                if (goldService.addGold(currentUser.getId(), amount)) {
                    new Alert(Alert.AlertType.INFORMATION, "Recharge réussie !").show();
                    showSection("Profile"); // Redirect to profile to see the new balance
                }
            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "Montant invalide").show();
            }
        });

        VBox box = new VBox(20, amountField, cardField, rechargeBtn);
        box.setPadding(new Insets(20));
        box.setStyle("-fx-background-color: white; -fx-background-radius: 15;");
        return box;
    }

    private VBox createGoldSpaceView() {
        Optional<Gold> goldOpt = goldService.getGoldByUserId(currentUser.getId());
        if (goldOpt.isEmpty()) {
            boolean created = goldService.createGoldAccount(currentUser.getId());
            if (created) {
                goldOpt = goldService.getGoldByUserId(currentUser.getId());
            }
        }

        if (goldOpt.isEmpty()) {
            Label errorLabel = new Label("Impossible d'accéder à votre compte Gold.\n" +
                    "Assurez-vous que la table 'gold' existe dans la base de données.");
            errorLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold; -fx-text-alignment: center;");
            VBox errorBox = new VBox(20, errorLabel);
            errorBox.setAlignment(Pos.CENTER);
            errorBox.setPadding(new Insets(50));
            return errorBox;
        }

        final Gold gold = goldOpt.get();
        Label soldeLabel = new Label("Solde actuel : " + gold.getSolde() + " Gold");
        soldeLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #f39c12;");

        // Formulaire de recharge
        TextField amountField = createTextField("Montant (ex: 50)");
        TextField cardField = createTextField("Numéro de carte (16 chiffres)");
        TextField expiryField = createTextField("MM/AA");
        TextField cvcField = createTextField("CVC");

        Button rechargeBtn = new Button("Valider la recharge");
        rechargeBtn.getStyleClass().add("primary-button");
        rechargeBtn.setMaxWidth(Double.MAX_VALUE);
        rechargeBtn.setOnAction(e -> {
            try {
                double amount = Double.parseDouble(amountField.getText());
                if (amount <= 0) throw new NumberFormatException();
                
                if (goldService.addGold(currentUser.getId(), amount)) {
                    new Alert(Alert.AlertType.INFORMATION, "Recharge de " + amount + " Gold réussie !").show();
                    showSection("GoldSpace"); // Refresh
                }
            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "Veuillez entrer un montant valide.").show();
            }
        });

        VBox rechargeBox = new VBox(10, new Label("Recharger mon compte"), amountField, cardField, new HBox(10, expiryField, cvcField), rechargeBtn);
        rechargeBox.setPadding(new Insets(15));
        rechargeBox.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 10; -fx-border-color: #dee2e6; -fx-border-radius: 10;");

        // Historique des transactions
        Label histLabel = new Label("Historique récent");
        histLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        VBox historyContainer = new VBox(10);
        java.util.List<GoldOperation> ops = goldOpService.getOperationsByGoldId(gold.getId());
        for (GoldOperation op : ops) {
            HBox opRow = new HBox(15);
            opRow.setAlignment(Pos.CENTER_LEFT);
            opRow.setPadding(new Insets(10));
            opRow.setStyle("-fx-background-color: white; -fx-border-color: #eee; -fx-border-radius: 5;");

            Label typeLabel = new Label(op.getType());
            typeLabel.setPrefWidth(100);
            Label amountLabel = new Label(op.getMontant() + " G");
            amountLabel.setPrefWidth(80);
            Label statusLabel = new Label(op.getStatus());
            statusLabel.setStyle(op.getStatus().equals("ANNULE") ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
            
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button cancelBtn = new Button("Annuler");
            cancelBtn.getStyleClass().add("secondary-button");
            cancelBtn.setDisable(op.getStatus().equals("ANNULE"));
            cancelBtn.setOnAction(e -> {
                if (goldOpService.cancelOperation(op.getId())) {
                    // Si on annule, on doit retirer le solde (simulation simple)
                    goldService.updateSolde(currentUser.getId(), gold.getSolde() - op.getMontant());
                    showSection("GoldSpace");
                }
            });

            opRow.getChildren().addAll(typeLabel, amountLabel, statusLabel, spacer, cancelBtn);
            historyContainer.getChildren().add(opRow);
        }

        ScrollPane scrollHistory = new ScrollPane(historyContainer);
        scrollHistory.setFitToWidth(true);
        scrollHistory.setPrefHeight(200);
        scrollHistory.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        VBox mainBox = new VBox(20, soldeLabel, rechargeBox, histLabel, scrollHistory);
        mainBox.setPadding(new Insets(20));
        return mainBox;
    }

    private VBox createBlogingView() {
        VBox mainBox = new VBox(25);
        mainBox.setPadding(new Insets(24));
        mainBox.getStyleClass().addAll("content-panel", "community-panel");

        VBox header = new VBox(10);
        header.getStyleClass().addAll("market-header", "community-header");
        header.setAlignment(Pos.CENTER_LEFT);

        Label sectionTitle = new Label("Community Feed");
        sectionTitle.getStyleClass().add("community-title");

        Label sectionSubtitle = new Label("Publiez, générez et parcourez les actualités de la communauté avec le même style Marketplace.");
        sectionSubtitle.getStyleClass().add("community-description");

        header.getChildren().addAll(sectionTitle, sectionSubtitle);

        // --- Zone d'ajout de post ---
        VBox addPostBox = new VBox(16);
        addPostBox.getStyleClass().add("community-card");
        addPostBox.setPadding(new Insets(24));

        Label addTitle = new Label("Nouveau Post");
        addTitle.getStyleClass().add("page-title");
        addTitle.setStyle("-fx-font-size: 20px;");

        TextField titleField = new TextField();
        titleField.setPromptText("Titre de votre post");
        titleField.getStyleClass().addAll("community-input-field");

        TextArea contentArea = new TextArea();
        contentArea.setPromptText("De quoi voulez-vous parler ?");
        contentArea.setPrefRowCount(5);
        contentArea.getStyleClass().addAll("community-input-field", "community-text-area");

        Label aiHint = new Label("Ou utilise l'IA pour créer un post automatiquement.");
        aiHint.getStyleClass().add("helper-text");

        TextField aiThemeField = new TextField();
        aiThemeField.setPromptText("Sujet pour l'IA (ex : astuces gaming, événement, ambiance team)");
        aiThemeField.getStyleClass().addAll("community-input-field");

        ComboBox<String> aiToneCombo = new ComboBox<>(FXCollections.observableArrayList(
                "dynamique", "inspirant", "convivial", "professionnel"));
        aiToneCombo.setValue("dynamique");
        aiToneCombo.setPrefWidth(220);
        aiToneCombo.getStyleClass().addAll("community-input-field");

        Button aiGenerateBtn = new Button("Générer avec IA");
        aiGenerateBtn.getStyleClass().addAll("market-action-btn", "btn-ai");
        aiGenerateBtn.setPrefWidth(180);
        aiGenerateBtn.setOnAction(e -> {
            String rawTheme = aiThemeField.getText().trim();
            String theme = rawTheme.isEmpty() ? "actualité gaming et lifestyle" : rawTheme;
            String tone = aiToneCombo.getValue();
            aiGenerateBtn.setDisable(true);
            aiGenerateBtn.setText("Génération...");

            Task<String> task = new Task<>() {
                @Override
                protected String call() {
                    return aiService.generateCommunityPost(theme, tone);
                }
            };
            task.setOnSucceeded(evt -> {
                String aiResult = task.getValue();
                String[] parsed = parseGeneratedPost(aiResult);
                if (parsed != null) {
                    String generatedTitle = parsed[0];
                    String generatedContent = parsed[1];
                    
                    // Filtrer les mots interdits dans le titre généré
                    if (badWordsService.containsBadWords(generatedTitle)) {
                        generatedTitle = badWordsService.filterBadWords(generatedTitle);
                    }
                    
                    // Filtrer les mots interdits dans le contenu généré
                    if (badWordsService.containsBadWords(generatedContent)) {
                        generatedContent = badWordsService.filterBadWords(generatedContent);
                    }
                    
                    titleField.setText(generatedTitle);
                    contentArea.setText(generatedContent);
                } else {
                    new Alert(Alert.AlertType.ERROR, "Impossible de générer le post IA. Réponse : " + aiResult).show();
                }
                aiGenerateBtn.setDisable(false);
                aiGenerateBtn.setText("Générer avec IA");
            });
            task.setOnFailed(evt -> {
                new Alert(Alert.AlertType.ERROR, "Erreur lors de la génération IA.").show();
                aiGenerateBtn.setDisable(false);
                aiGenerateBtn.setText("Générer avec IA");
            });
            new Thread(task).start();
        });

        Button postBtn = new Button("Publier");
        postBtn.getStyleClass().addAll("market-action-btn", "btn-sell");
        postBtn.setPrefWidth(180);
        postBtn.setOnAction(e -> {
            String title = titleField.getText().trim();
            String content = contentArea.getText().trim();

            if (title.length() < 5) {
                new Alert(Alert.AlertType.WARNING, "Le titre doit faire au moins 5 caractères.").show();
                return;
            }
            if (content.length() < 10) {
                new Alert(Alert.AlertType.WARNING, "Le contenu doit faire au moins 10 caractères.").show();
                return;
            }

            // Vérifier les mots interdits dans le titre
            if (badWordsService.containsBadWords(title)) {
                title = badWordsService.filterBadWords(title);
                new Alert(Alert.AlertType.WARNING, "Le titre contenait des mots non autorisés. Ils ont été filtrés.").show();
            }

            // Vérifier les mots interdits dans le contenu
            if (badWordsService.containsBadWords(content)) {
                content = badWordsService.filterBadWords(content);
                new Alert(Alert.AlertType.WARNING, "Le contenu contenait des mots non autorisés. Ils ont été filtrés.").show();
            }

            Post p = new Post();
            p.setIdUtilisateur(currentUser.getId());
            p.setTitre(title);
            p.setContenu(content);
            if (blogService.addPost(p)) {
                titleField.clear();
                contentArea.clear();
                aiThemeField.clear();
                showSection("Bloging");
            } else {
                new Alert(Alert.AlertType.ERROR, "Erreur lors de la publication du post. Vérifiez votre connexion.").show();
            }
        });

        HBox buttonRow = new HBox(12, aiGenerateBtn, postBtn);
        buttonRow.setAlignment(Pos.CENTER_RIGHT);

        addPostBox.getChildren().addAll(addTitle, titleField, contentArea, aiHint, aiThemeField, aiToneCombo, buttonRow);

        // --- Liste des posts ---
        Label recentLabel = new Label("Actualités de la communauté");
        recentLabel.getStyleClass().addAll("page-title");
        recentLabel.setStyle("-fx-font-size: 18px;");

        VBox postsList = new VBox(18);
        List<Post> allPosts = blogService.getAllPosts();

        if (allPosts.isEmpty()) {
            Label noPosts = new Label("Aucun post pour le moment. Soyez le premier à publier !");
            noPosts.getStyleClass().add("community-description");
            postsList.getChildren().add(noPosts);
        }

        for (Post p : allPosts) {
            VBox postCard = new VBox(14);
            postCard.getStyleClass().add("community-card");
            postCard.setPadding(new Insets(18));

            HBox postHeader = new HBox(10);
            postHeader.setAlignment(Pos.CENTER_LEFT);
            Label authorLabel = new Label(p.getNomAuteur() != null ? p.getNomAuteur() : "Anonyme");
            authorLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1a2a44;");
            Label dateLabel = new Label(" • " + (p.getDateCreation() != null ? p.getDateCreation().toString().replace("T", " ") : "Date inconnue"));
            dateLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");
            
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            
            postHeader.getChildren().addAll(authorLabel, dateLabel, spacer);

            // Menu d'actions si c'est notre post
            if (p.getIdUtilisateur() == currentUser.getId()) {
                Button editBtn = new Button("✎");
                editBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #3498db; -fx-cursor: hand; -fx-font-size: 14px;");
                editBtn.setOnAction(e -> showEditPostDialog(p));

                Button deleteBtn = new Button("🗑");
                deleteBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #e74c3c; -fx-cursor: hand; -fx-font-size: 14px;");
                deleteBtn.setOnAction(e -> {
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer ce post ?", ButtonType.YES, ButtonType.NO);
                    alert.showAndWait().ifPresent(res -> {
                        if (res == ButtonType.YES) {
                            if (blogService.deletePost(p.getId(), currentUser.getId())) {
                                showSection("Bloging");
                            } else {
                                new Alert(Alert.AlertType.ERROR, "Erreur lors de la suppression du post (contraintes SQL).").show();
                            }
                        }
                    });
                });
                postHeader.getChildren().addAll(editBtn, deleteBtn);
            }

            Label postTitre = new Label(p.getTitre());
            postTitre.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #2c3e50;");
            
            Label postContenu = new Label(p.getContenu());
            postContenu.setWrapText(true);
            postContenu.setStyle("-fx-font-size: 14px; -fx-text-fill: #34495e;");

            // --- Likes ---
            int likes = blogService.getLikeCount(p.getId());
            Button likeBtn = new Button("❤ " + likes + " Likes");
            likeBtn.getStyleClass().addAll("card-action-btn");
            likeBtn.setOnAction(e -> {
                if (blogService.toggleLike(p.getId(), currentUser.getId())) showSection("Bloging");
            });

            Button shareTwitterBtn = new Button("𝕏 Partager Twitter");
            shareTwitterBtn.getStyleClass().addAll("card-action-btn", "btn-twitter");
            shareTwitterBtn.setStyle("-fx-background-color: #1DA1F2;");
            shareTwitterBtn.setOnAction(e -> {
                boolean success = twitterService.sharePostToTwitter(p);
                if (success) {
                    new Alert(Alert.AlertType.INFORMATION, "Post partagé avec succès sur Twitter ! 🎉").show();
                } else {
                    new Alert(Alert.AlertType.WARNING, "Impossible de partager sur Twitter. Vérifiez la configuration.").show();
                }
            });

            HBox actionsRow = new HBox(12, likeBtn, shareTwitterBtn);
            actionsRow.setAlignment(Pos.CENTER_LEFT);

            // --- Commentaires ---
            VBox commentsBox = new VBox(10);
            commentsBox.getStyleClass().add("community-comment-box");
            
            List<Comment> comments = blogService.getCommentsByPost(p.getId());
            if (comments.isEmpty()) {
                Label noComments = new Label("Aucun commentaire.");
                noComments.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 11px;");
                commentsBox.getChildren().add(noComments);
            } else {
                for (Comment c : comments) {
                    VBox cItem = new VBox(2);
                    HBox cHeader = new HBox(5);
                    Label cAuthor = new Label(c.getNomAuteur());
                    cAuthor.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
                    
                    Region cSpacer = new Region();
                    HBox.setHgrow(cSpacer, Priority.ALWAYS);
                    
                    cHeader.getChildren().addAll(cAuthor, cSpacer);

                    if (c.getIdUtilisateur() == currentUser.getId()) {
                        Button editC = new Button("✎");
                        editC.setStyle("-fx-background-color: transparent; -fx-text-fill: #3498db; -fx-padding: 0 5 0 0; -fx-font-weight: bold; -fx-cursor: hand;");
                        editC.setOnAction(e -> showEditCommentDialog(c));

                        Button delC = new Button("×");
                        delC.setStyle("-fx-background-color: transparent; -fx-text-fill: #e74c3c; -fx-padding: 0; -fx-font-weight: bold; -fx-cursor: hand;");
                        delC.setOnAction(e -> {
                            if (blogService.deleteComment(c.getId(), currentUser.getId())) showSection("Bloging");
                        });
                        cHeader.getChildren().addAll(editC, delC);
                    }

                    Label cText = new Label(c.getContenu());
                    cText.setWrapText(true);
                    cText.setStyle("-fx-font-size: 12px; -fx-text-fill: #2c3e50;");
                    
                    cItem.getChildren().addAll(cHeader, cText);
                    commentsBox.getChildren().add(cItem);
                }
            }

            TextField addCommentField = new TextField();
            addCommentField.setPromptText("Ajouter un commentaire...");
            addCommentField.getStyleClass().addAll("community-input-field");
            addCommentField.setStyle("-fx-font-size: 12px;");
            addCommentField.setOnAction(e -> {
                if (addCommentField.getText().isBlank()) return;
                
                String commentText = addCommentField.getText();
                
                // Vérifier si le commentaire contient des mots interdits
                if (badWordsService.containsBadWords(commentText)) {
                    // Filtrer les mots interdits
                    String filteredText = badWordsService.filterBadWords(commentText);
                    
                    // Afficher un avertissement
                    new Alert(Alert.AlertType.WARNING, "Votre commentaire contient des mots non autorisés. Ils ont été remplacés par des astérisques.").show();
                    
                    commentText = filteredText;
                }
                
                Comment c = new Comment();
                c.setIdPost(p.getId());
                c.setIdUtilisateur(currentUser.getId());
                c.setContenu(commentText);
                if (blogService.addComment(c)) {
                    showSection("Bloging");
                } else {
                    new Alert(Alert.AlertType.ERROR, "Impossible de publier le commentaire. Vérifiez la structure de la table 'comment'.").show();
                }
            });

            postCard.getChildren().addAll(postHeader, postTitre, postContenu, actionsRow, commentsBox, addCommentField);
            postsList.getChildren().add(postCard);
        }

        mainBox.getChildren().addAll(header, addPostBox, recentLabel, postsList);
        return mainBox;
    }

    private String[] parseGeneratedPost(String aiResponse) {
        if (aiResponse == null || aiResponse.isBlank()) {
            return null;
        }
        String normalized = aiResponse.replace("\r", "").trim();
        if (normalized.contains("TITRE:") && normalized.contains("CONTENU:")) {
            String title = null;
            String content = null;
            String[] lines = normalized.split("\n");
            for (String line : lines) {
                if (line.toUpperCase().startsWith("TITRE:")) {
                    title = line.substring(line.indexOf(":") + 1).trim();
                } else if (line.toUpperCase().startsWith("CONTENU:")) {
                    content = line.substring(line.indexOf(":") + 1).trim();
                } else if (content != null) {
                    content += "\n" + line.trim();
                }
            }
            if (title != null && content != null && !title.isBlank() && !content.isBlank()) {
                return new String[]{ title, content };
            }
        }

        // Si le format n'est pas strict, on tente de séparer la première ligne du reste.
        String[] fallback = normalized.split("\n", 2);
        if (fallback.length == 2) {
            return new String[]{ fallback[0].trim(), fallback[1].trim() };
        }
        return null;
    }

    private void showEditPostDialog(Post p) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Modifier le post");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox content = new VBox(10);
        TextField title = new TextField(p.getTitre());
        TextArea text = new TextArea(p.getContenu());
        content.getChildren().addAll(new Label("Titre:"), title, new Label("Contenu:"), text);
        dialog.getDialogPane().setContent(content);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                String newTitle = title.getText().trim();
                String newContent = text.getText().trim();

                if (newTitle.length() < 5 || newContent.length() < 10) {
                    new Alert(Alert.AlertType.ERROR, "Modification refusée : titre (min 5) ou contenu (min 10) trop court.").show();
                    return;
                }

                p.setTitre(newTitle);
                p.setContenu(newContent);
                if (blogService.updatePost(p)) showSection("Bloging");
            }
        });
    }

    private void showEditCommentDialog(Comment c) {
        TextInputDialog dialog = new TextInputDialog(c.getContenu());
        dialog.setTitle("Modifier le commentaire");
        dialog.setHeaderText("Mettre à jour votre commentaire");
        dialog.setContentText("Contenu :");

        dialog.showAndWait().ifPresent(newContent -> {
            if (!newContent.trim().isEmpty() && !newContent.equals(c.getContenu())) {
                if (blogService.updateComment(c.getId(), newContent.trim(), currentUser.getId())) {
                    showSection("Bloging");
                }
            }
        });
    }

    private Node createMarketplaceView() {
        VBox marketRoot = new VBox(30);
        marketRoot.getStyleClass().add("content-panel");
        marketRoot.setPadding(new Insets(0, 40, 40, 40));

        // 1. Market Header
        VBox header = new VBox(25);
        header.getStyleClass().add("market-header");
        header.setAlignment(Pos.CENTER);

        Label marketTitle = new Label("Équipez votre setup avec le meilleur du gear gaming et des skins exclusifs.");
        marketTitle.getStyleClass().add("hero-description-text");
        marketTitle.setStyle("-fx-font-size: 18px;");

        HBox actionButtons = new HBox(15);
        actionButtons.setAlignment(Pos.CENTER);
        
        Button cartBtn = new Button("👜 Mon Panier (" + cart.size() + ")");
        cartBtn.getStyleClass().add("market-action-btn");
        cartBtn.setOnAction(e -> showCartDialog());

        Button sellBtn = new Button("🏷️ Vendre un Produit");
        sellBtn.getStyleClass().addAll("market-action-btn", "btn-sell");
        sellBtn.setOnAction(e -> showSellProductDialog());

        Button myProdsBtn = new Button("📦 Mes Produits");
        myProdsBtn.getStyleClass().add("market-action-btn");
        myProdsBtn.setOnAction(e -> {
            // Logic to show only user's products or open the management FXML
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ClientMarketplace.fxml"));
                Node view = loader.load();
                org.example.controller.ClientMarketplaceController controller = loader.getController();
                controller.setUser(currentUser);
                sectionCards.getChildren().setAll(view);
            } catch (IOException ex) { ex.printStackTrace(); }
        });

        Button favBtn = new Button("🔖 Favoris");
        favBtn.getStyleClass().add("market-action-btn");

        Button aiBtn = new Button("🤖 Assistant AI");
        aiBtn.getStyleClass().addAll("market-action-btn", "btn-ai");
        aiBtn.setOnAction(e -> showChatbotDialog());

        Button msgBtn = new Button("💬 Messages");
        msgBtn.getStyleClass().add("market-action-btn");
        msgBtn.setOnAction(e -> showSection("Inbox"));

        Button returnBtn = new Button("🔄 Commandes & Retours");
        returnBtn.getStyleClass().add("market-action-btn");
        returnBtn.setOnAction(e -> showSection("Orders"));

        actionButtons.getChildren().addAll(cartBtn, sellBtn, myProdsBtn, favBtn, aiBtn, msgBtn, returnBtn);

        // AJAX Search Bar
        HBox searchContainer = new HBox(10);
        searchContainer.getStyleClass().add("market-search-container");
        searchContainer.setAlignment(Pos.CENTER_LEFT);
        TextField searchField = new TextField();
        searchField.setPromptText("Rechercher un composant, un skin, une souris...");
        searchField.getStyleClass().add("market-search-field");
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchContainer.getChildren().addAll(new Label("🔍"), searchField);

        header.getChildren().addAll(marketTitle, actionButtons, searchContainer);

        // 2. Products Grid
        FlowPane productsGrid = new FlowPane(25, 25);
        productsGrid.setAlignment(Pos.TOP_LEFT);
        productsGrid.setPadding(new Insets(20, 0, 0, 0));

        // Load and Filter Logic (AJAX style with debounce)
        List<Produit> allProducts = produitService.afficherAll();
        FilteredList<Produit> filteredList = new FilteredList<>(FXCollections.observableArrayList(allProducts), p -> true);

        PauseTransition debounce = new PauseTransition(Duration.millis(300));
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            debounce.setOnFinished(e -> {
                filteredList.setPredicate(p -> {
                    if (newVal == null || newVal.isBlank()) return true;
                    String lower = newVal.toLowerCase();
                    boolean matchesName = p.getName() != null && p.getName().toLowerCase().contains(lower);
                    boolean matchesDesc = p.getDescription() != null && p.getDescription().toLowerCase().contains(lower);
                    boolean matchesCat = p.getCategoryName() != null && p.getCategoryName().toLowerCase().contains(lower);
                    return matchesName || matchesDesc || matchesCat;
                });
                renderProductGrid(productsGrid, filteredList);
            });
            debounce.playFromStart();
        });

        renderProductGrid(productsGrid, filteredList);

        // Floating Chat Buttons (like in image)
        StackPane container = new StackPane();
        VBox fabContainer = new VBox(15);
        fabContainer.getStyleClass().add("fab-container");
        fabContainer.setAlignment(Pos.BOTTOM_RIGHT);
        fabContainer.setPickOnBounds(false);

        Button chatBtn = new Button("💬");
        chatBtn.getStyleClass().addAll("fab-btn", "fab-chat");
        chatBtn.setOnAction(e -> showSection("Inbox"));

        Button supportBtn = new Button("🎧");
        supportBtn.getStyleClass().add("fab-btn");
        supportBtn.setOnAction(e -> {
            new Alert(Alert.AlertType.INFORMATION, "Support technique bientôt disponible !").show();
        });
        
        fabContainer.getChildren().addAll(chatBtn, supportBtn);

        marketRoot.getChildren().addAll(header, productsGrid);
        container.getChildren().addAll(marketRoot, fabContainer);

        return container;
    }

    private void renderProductGrid(FlowPane grid, List<Produit> products) {
        grid.getChildren().clear();
        if (products.isEmpty()) {
            VBox noResults = new VBox(20);
            noResults.setAlignment(Pos.CENTER);
            noResults.setMinWidth(800);
            noResults.setPadding(new Insets(100, 0, 0, 0));
            
            Label icon = new Label("🔍");
            icon.setStyle("-fx-font-size: 50;");
            Label msg = new Label("Aucun produit ne correspond à votre recherche.");
            msg.getStyleClass().add("hero-description-text");
            
            noResults.getChildren().addAll(icon, msg);
            grid.getChildren().add(noResults);
        } else {
            for (Produit p : products) {
                grid.getChildren().add(createProductCard(p));
            }
        }
    }

    private VBox createProductCard(Produit p) {
        VBox card = new VBox();
        card.getStyleClass().add("product-card");
        card.setPrefWidth(280);

        // Image section
        StackPane imgContainer = new StackPane();
        imgContainer.getStyleClass().add("product-image-container");
        
        ImageView iv = new ImageView();
        iv.setFitWidth(280);
        iv.setFitHeight(180);
        iv.setPreserveRatio(true);
        try {
            if (p.getImage() != null && !p.getImage().isEmpty()) {
                iv.setImage(new Image(p.getImage(), true));
            } else {
                // Placeholder
                Label ph = new Label("🖼️");
                ph.setStyle("-fx-font-size: 40;");
                imgContainer.getChildren().add(ph);
            }
        } catch (Exception e) { iv.setImage(null); }
        
        Label catTag = new Label(p.getCategoryName() != null ? p.getCategoryName().toUpperCase() : "GAMING");
        catTag.getStyleClass().add("category-tag");
        StackPane.setAlignment(catTag, Pos.TOP_LEFT);
        StackPane.setMargin(catTag, new Insets(15));

        imgContainer.getChildren().addAll(iv, catTag);

        // Info section
        VBox info = new VBox(10);
        info.getStyleClass().add("product-info-container");

        Label title = new Label(p.getName().toUpperCase());
        title.getStyleClass().add("product-title");
        
        Label stock = new Label("Stock: " + p.getStock());
        stock.getStyleClass().add("product-stock");

        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER_LEFT);
        
        Text price = new Text(String.format("%.2f", p.getPrice()));
        price.getStyleClass().add("product-price");
        Text curr = new Text(" DT");
        curr.getStyleClass().add("product-currency");
        TextFlow priceFlow = new TextFlow(price, curr);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button buyBtn = new Button("🛒");
        buyBtn.getStyleClass().add("card-action-btn");
        buyBtn.setOnAction(e -> {
            cart.add(p);
            new Alert(Alert.AlertType.INFORMATION, p.getName() + " ajouté au panier !").show();
            showSection("Marketplace"); // Refresh to update cart count
        });

        Button chatBtn = new Button("💬");
        chatBtn.getStyleClass().add("card-chat-btn");
        chatBtn.setOnAction(e -> showNegotiationDialog(p));
        
        Button compareBtn = new Button("⚖");
        compareBtn.getStyleClass().add("card-chat-btn"); // Reuse style
        compareBtn.setOnAction(e -> showCompareDialog(p));
        
        HBox actions = new HBox(8, buyBtn, chatBtn, compareBtn);

        footer.getChildren().addAll(priceFlow, spacer, actions);

        info.getChildren().addAll(title, stock, footer);
        card.getChildren().addAll(imgContainer, info);

        return card;
    }

    private void showCartDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Mon Panier");
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());
        dialog.getDialogPane().getStyleClass().add("dialog-pane");
        
        ButtonType checkoutType = new ButtonType("Terminer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(checkoutType, ButtonType.CLOSE);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setMinWidth(450);
        content.setStyle("-fx-background-color: #1a082e;");

        if (cart.isEmpty()) {
            Label emptyLabel = new Label("Votre panier est vide.");
            emptyLabel.setStyle("-fx-text-fill: #b2bec3; -fx-font-size: 14px;");
            content.getChildren().add(emptyLabel);
        } else {
            double subtotal = 0;
            for (Produit p : cart) {
                HBox row = new HBox(15);
                row.getStyleClass().add("cart-item-row");
                row.setAlignment(Pos.CENTER_LEFT);
                
                Label name = new Label(p.getName());
                name.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
                
                Label price = new Label(String.format("%.2f DT", p.getPrice()));
                price.setStyle("-fx-text-fill: #00d2ff;");
                
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                
                Button remove = new Button("✕");
                remove.setStyle("-fx-background-color: #ff7675; -fx-text-fill: white; -fx-background-radius: 5;");
                remove.setOnAction(e -> {
                    cart.remove(p);
                    dialog.close();
                    showCartDialog();
                });
                
                row.getChildren().addAll(name, spacer, price, remove);
                content.getChildren().add(row);
                subtotal += p.getPrice();
            }
            
            Separator sep = new Separator();
            sep.setOpacity(0.2);
            
            // Calculs avancés
            double taxRate = 0.19; // 19% TVA
            double platformFees = 2.50; // Frais de service fixes
            double taxStamp = 1.00; // Timbre fiscal
            
            double taxAmount = subtotal * taxRate;
            double total = subtotal + taxAmount + platformFees + taxStamp;
            
            VBox summaryBox = new VBox(5);
            summaryBox.setStyle("-fx-padding: 10 0;");
            
            summaryBox.getChildren().addAll(
                createCartSummaryRow("Sous-total:", subtotal),
                createCartSummaryRow("TVA (19%):", taxAmount),
                createCartSummaryRow("Frais de service:", platformFees),
                createCartSummaryRow("Timbre fiscal:", taxStamp)
            );
            
            Label totalLabel = new Label("TOTAL À PAYER: " + String.format("%.2f DT", total));
            totalLabel.getStyleClass().add("cart-total-label");
            totalLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #00cec9; -fx-font-weight: bold; -fx-padding: 10 0;");
            
            content.getChildren().addAll(sep, summaryBox, new Separator(), totalLabel);
        }

        dialog.getDialogPane().setContent(content);
        dialog.showAndWait().ifPresent(response -> {
            if (response == checkoutType) {
                // To be implemented: Stripe payment or local payment
                handleCheckout();
            }
        });
    }

    private HBox createCartSummaryRow(String label, double value) {
        HBox row = new HBox();
        Label l = new Label(label);
        l.setStyle("-fx-text-fill: #b2bec3;");
        Label v = new Label(String.format("%.2f DT", value));
        v.setStyle("-fx-text-fill: white;");
        Region s = new Region();
        HBox.setHgrow(s, Priority.ALWAYS);
        row.getChildren().addAll(l, s, v);
        return row;
    }

    private void handleCheckout() {
          double subtotal = cart.stream().mapToDouble(Produit::getPrice).sum();
          double tax = subtotal * 0.19;
          double fees = 2.50;
          double stamp = 1.00;
          double total = subtotal + tax + fees + stamp;

          // Appel au service Stripe (Utilisation de "usd" car "tnd" nécessite un compte bancaire spécifique sur Stripe)
          String paymentStatus = stripeService.processPayment(total, "usd");

          if ("succeeded".equals(paymentStatus)) {
              if (orderService.createOrder(currentUser.getId(), cart, subtotal, tax, fees, stamp)) {
                  String pdfPath = invoiceService.generateInvoice(currentUser, cart, total);
                  cart.clear();
                  Alert alert = new Alert(Alert.AlertType.INFORMATION);
                  alert.setTitle("Paiement Réussi");
                  alert.setHeaderText("Paiement Stripe validé !");
                  alert.setContentText("Votre commande a été validée avec succès.\nFacture générée : " + pdfPath);
                  alert.showAndWait();
                  showSection("Marketplace");
              } else {
                  new Alert(Alert.AlertType.ERROR, "Erreur lors de l'enregistrement de la commande.").show();
              }
          } else {
              new Alert(Alert.AlertType.ERROR, "Le paiement Stripe a échoué.").show();
          }
      }

     private void showNegotiationDialog(Produit p) {
        if (p.getSellerId() == currentUser.getId()) {
            new Alert(Alert.AlertType.WARNING, "C'est votre propre produit !").show();
            return;
        }
        openChat(p.getSellerId(), "Vendeur #" + p.getSellerId(), "Produit: " + p.getName());
    }

    private void openChat(int otherUserId, String chatTitle, String subTitle) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Chat - " + chatTitle);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().setPrefSize(500, 650);
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());

        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: #f0f2f5;");

        // Header du chat
        HBox header = new HBox(15);
        header.setPadding(new Insets(15));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: white; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        
        Label avatar = new Label("👤");
        avatar.setStyle("-fx-font-size: 24px; -fx-background-color: #e4e6eb; -fx-background-radius: 50; -fx-padding: 5;");
        
        VBox sellerInfo = new VBox(2);
        Label sellerName = new Label(chatTitle);
        sellerName.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        Label productLabel = new Label(subTitle);
        productLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #65676b;");
        sellerInfo.getChildren().addAll(sellerName, productLabel);
        
        header.getChildren().addAll(avatar, sellerInfo);

        // Zone des messages
        ScrollPane scrollPane = new ScrollPane();
        VBox messageContainer = new VBox(12);
        messageContainer.setPadding(new Insets(20));
        messageContainer.setStyle("-fx-background-color: transparent;");
        scrollPane.setContent(messageContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(450);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.vvalueProperty().bind(messageContainer.heightProperty());

        // Zone d'input
        HBox inputArea = new HBox(10);
        inputArea.setPadding(new Insets(15));
        inputArea.setAlignment(Pos.CENTER);
        inputArea.setStyle("-fx-background-color: white;");

        TextField inputField = new TextField();
        inputField.setPromptText("Écrivez un message...");
        inputField.setStyle("-fx-background-radius: 20; -fx-background-color: #f0f2f5; -fx-padding: 8 15;");
        HBox.setHgrow(inputField, Priority.ALWAYS);

        Button voiceBtn = new Button("🎤");
        voiceBtn.setStyle("-fx-background-color: #42b72a; -fx-text-fill: white; -fx-background-radius: 50; -fx-min-width: 40; -fx-min-height: 40;");
        
        Button sendBtn = new Button("➤");
        sendBtn.setStyle("-fx-background-color: #0084ff; -fx-text-fill: white; -fx-background-radius: 50; -fx-min-width: 40; -fx-min-height: 40; -fx-font-size: 16px;");

        inputArea.getChildren().addAll(voiceBtn, inputField, sendBtn);
        root.getChildren().addAll(header, scrollPane, inputArea);

        // Logique d'envoi texte
        Runnable sendAction = () -> {
            String text = inputField.getText().trim();
            if (!text.isEmpty()) {
                if (messageService.sendMessage(currentUser.getId(), otherUserId, text, "text")) {
                    inputField.clear();
                }
            }
        };
        sendBtn.setOnAction(e -> sendAction.run());
        inputField.setOnAction(e -> sendAction.run());

        // Logique Vocale Native
        final TargetDataLine[] lineWrapper = {null};
        final ByteArrayOutputStream[] outWrapper = {null};
        final boolean[] isRecording = {false};

        voiceBtn.setOnAction(e -> {
            if (!isRecording[0]) {
                try {
                    AudioFormat format = new AudioFormat(44100, 16, 1, true, false);
                    DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
                    if (!AudioSystem.isLineSupported(info)) {
                        new Alert(Alert.AlertType.ERROR, "Microphone non supporté.").show();
                        return;
                    }
                    lineWrapper[0] = (TargetDataLine) AudioSystem.getLine(info);
                    lineWrapper[0].open(format);
                    lineWrapper[0].start();
                    isRecording[0] = true;
                    outWrapper[0] = new ByteArrayOutputStream();
                    voiceBtn.setText("⏹");
                    voiceBtn.setStyle("-fx-background-color: #fa3e3e; -fx-text-fill: white; -fx-background-radius: 50; -fx-min-width: 40; -fx-min-height: 40;");

                    Thread t = new Thread(() -> {
                        byte[] buffer = new byte[4096];
                        while (isRecording[0]) {
                            int count = lineWrapper[0].read(buffer, 0, buffer.length);
                            if (count > 0) outWrapper[0].write(buffer, 0, count);
                        }
                    });
                    t.start();
                } catch (Exception ex) { ex.printStackTrace(); }
            } else {
                isRecording[0] = false;
                if (lineWrapper[0] != null) {
                    lineWrapper[0].stop();
                    lineWrapper[0].close();
                }
                voiceBtn.setText("🎤");
                voiceBtn.setStyle("-fx-background-color: #42b72a; -fx-text-fill: white; -fx-background-radius: 50; -fx-min-width: 40; -fx-min-height: 40;");
                
                byte[] audioData = outWrapper[0].toByteArray();
                if (audioData.length > 1000) {
                    try {
                        AudioFormat format = new AudioFormat(44100, 16, 1, true, false);
                        InputStream bais = new ByteArrayInputStream(audioData);
                        AudioInputStream ais = new AudioInputStream(bais, format, audioData.length / format.getFrameSize());
                        ByteArrayOutputStream wavOut = new ByteArrayOutputStream();
                        int bytesWritten = AudioSystem.write(ais, AudioFileFormat.Type.WAVE, wavOut);
                        String base64;
                        if (bytesWritten > 0) {
                            base64 = "data:audio/wav;base64," + Base64.getEncoder().encodeToString(wavOut.toByteArray());
                        } else {
                            base64 = "data:audio/pcm;base64," + Base64.getEncoder().encodeToString(audioData);
                        }
                        messageService.sendMessage(currentUser.getId(), otherUserId, base64, "voice");
                    } catch (Exception ex) { 
                        ex.printStackTrace();
                        String base64 = "data:audio/pcm;base64," + Base64.getEncoder().encodeToString(audioData);
                        messageService.sendMessage(currentUser.getId(), otherUserId, base64, "voice");
                    }
                }
            }
        });

        // Polling pour l'affichage
        java.util.Set<Integer> displayedIds = new java.util.HashSet<>();
        PauseTransition polling = new PauseTransition(Duration.seconds(1));
        polling.setOnFinished(ev -> {
            if (dialog.isShowing()) {
                List<String[]> msgs = messageService.getMessagesDetailed(currentUser.getId(), otherUserId);
                for (String[] m : msgs) {
                    int id = Integer.parseInt(m[4]);
                    if (!displayedIds.contains(id)) {
                        displayedIds.add(id);
                        int senderId = Integer.parseInt(m[0].trim());
                        boolean isSent = (senderId == currentUser.getId());
                        
                        // Debug pour vérifier les IDs en cas de problème
                        // System.out.println("Msg ID: " + id + " | Sender: " + senderId + " | CurrentUser: " + currentUser.getId() + " | isSent: " + isSent);

                        String type = m[2];
                        String content = m[1];
                        String time = m[3] != null && m[3].length() >= 16 ? m[3].substring(11, 16) : "--:--";

                        VBox bubbleContainer = new VBox(2);
                        bubbleContainer.setAlignment(isSent ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

                        VBox msgBox = new VBox(5);
                        msgBox.setPadding(new Insets(10, 15, 10, 15));
                        msgBox.setMaxWidth(320);
                        
                        String bubbleStyle = isSent 
                            ? "-fx-background-color: #0084ff; -fx-background-radius: 18 18 2 18;" 
                            : "-fx-background-color: white; -fx-background-radius: 18 18 18 2; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 5, 0, 0, 2);";
                        msgBox.setStyle(bubbleStyle);
                        
                        if ("voice".equals(type)) {
                            HBox voiceUI = new HBox(8);
                            voiceUI.setAlignment(Pos.CENTER_LEFT);
                            Label icon = new Label("▶");
                            icon.setStyle(isSent ? "-fx-text-fill: white; -fx-font-size: 16px;" : "-fx-text-fill: #0084ff; -fx-font-size: 16px;");
                            Label l = new Label("Message Vocal");
                            l.setStyle(isSent ? "-fx-text-fill: white; -fx-font-weight: bold;" : "-fx-text-fill: black; -fx-font-weight: bold;");
                            voiceUI.getChildren().addAll(icon, l);
                            msgBox.setCursor(Cursor.HAND);
                            msgBox.setOnMouseClicked(me -> playVoice(content));
                            msgBox.getChildren().add(voiceUI);
                        } else {
                            Label l = new Label(content);
                            l.setWrapText(true);
                            l.setStyle(isSent ? "-fx-text-fill: white; -fx-font-size: 13px;" : "-fx-text-fill: black; -fx-font-size: 13px;");
                            msgBox.getChildren().add(l);
                        }

                        Label timeLabel = new Label(time);
                        timeLabel.setStyle("-fx-font-size: 9px; -fx-text-fill: #65676b; -fx-padding: 0 5 0 5;");
                        
                        bubbleContainer.getChildren().addAll(msgBox, timeLabel);
                        messageContainer.getChildren().add(bubbleContainer);
                    }
                }
                messageService.markAsRead(currentUser.getId(), otherUserId);
                polling.playFromStart();
            }
        });
        polling.play();

        dialog.getDialogPane().setContent(root);
        dialog.show();
    }

    private Node createOrdersHistoryView() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.getStyleClass().add("section-container");

        Label title = new Label("Historique de vos commandes");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");

        VBox orderList = new VBox(15);
        List<org.example.model.Order> orders = orderService.getOrdersByUser(currentUser.getId());

        if (orders.isEmpty()) {
            Label empty = new Label("Vous n'avez passé aucune commande.");
            empty.setStyle("-fx-text-fill: #636e72; -fx-font-style: italic;");
            orderList.getChildren().add(empty);
        } else {
            for (org.example.model.Order o : orders) {
                HBox card = new HBox(20);
                card.getStyleClass().add("card");
                card.setPadding(new Insets(20));
                card.setAlignment(Pos.CENTER_LEFT);
                card.setStyle("-fx-background-color: #2d3436; -fx-background-radius: 10;");

                VBox info = new VBox(8);
                Label orderId = new Label("Commande #" + o.getId());
                orderId.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16px;");
                
                Label date = new Label("Date : " + o.getCreatedAt().toString().substring(0, 16));
                date.setStyle("-fx-text-fill: #b2bec3;");
                
                Label amount = new Label("Total : " + o.getTotalAmount() + " DT");
                amount.setStyle("-fx-text-fill: #00d2d3; -fx-font-weight: bold;");

                Label status = new Label("Statut : " + o.getStatus());
                status.setStyle("-fx-text-fill: #feca57;");

                info.getChildren().addAll(orderId, date, amount, status);

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                Button invoiceBtn = new Button("📄 FACTURE PDF");
                invoiceBtn.setStyle("-fx-background-color: #0984e3; -fx-text-fill: white; -fx-font-weight: bold; -fx-margin-right: 10;");
                invoiceBtn.setOnAction(e -> {
                    List<Produit> items = orderService.getOrderItems(o.getId());
                    String path = invoiceService.generateInvoice(currentUser, items, o.getTotalAmount());
                    if (path != null) {
                        File file = new File(path);
                        if (file.exists()) {
                            getHostServices().showDocument(file.toURI().toString());
                        } else {
                            new Alert(Alert.AlertType.ERROR, "Le fichier n'a pas pu être trouvé.").show();
                        }
                    } else {
                        new Alert(Alert.AlertType.ERROR, "Erreur lors de la génération de la facture.").show();
                    }
                });

                Button returnBtn = new Button("DEMANDER UN RETOUR");
                returnBtn.setStyle("-fx-background-color: #ff4757; -fx-text-fill: white; -fx-font-weight: bold;");
                returnBtn.setOnAction(e -> {
                    TextInputDialog tid = new TextInputDialog();
                    tid.setTitle("Demande de retour");
                    tid.setHeaderText("Pourquoi souhaitez-vous retourner la commande #" + o.getId() + " ?");
                    tid.setContentText("Raison :");
                    tid.showAndWait().ifPresent(reason -> {
                        if (orderService.createReturn(o.getId(), reason)) {
                            new Alert(Alert.AlertType.INFORMATION, "Demande de retour envoyée !").show();
                        } else {
                            new Alert(Alert.AlertType.ERROR, "Erreur lors de l'envoi de la demande.").show();
                        }
                    });
                });

                card.getChildren().addAll(info, spacer, invoiceBtn, returnBtn);
                orderList.getChildren().add(card);
            }
        }

        root.getChildren().addAll(title, orderList);
        return root;
    }

    private Node createInboxView() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.getStyleClass().add("section-container");

        Label title = new Label("Vos Conversations");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");

        VBox convList = new VBox(10);
        convList.setPadding(new Insets(10));

        List<String[]> conversations = messageService.getConversations(currentUser.getId());
        if (conversations.isEmpty()) {
            Label empty = new Label("Aucune conversation pour le moment.");
            empty.setStyle("-fx-text-fill: #636e72; -fx-font-style: italic;");
            convList.getChildren().add(empty);
        } else {
            for (String[] conv : conversations) {
                int otherUserId = Integer.parseInt(conv[0]);
                String lastContent = conv[1];
                String lastType = conv[2];
                String lastDate = conv[3].substring(0, 16); // YYYY-MM-DD HH:mm
                int unreadCount = Integer.parseInt(conv[4]);

                Optional<User> otherUserOpt = userService.findById(otherUserId);
                String name = otherUserOpt.map(u -> u.getNom() + " " + u.getPrenom()).orElse("Utilisateur #" + otherUserId);

                HBox card = new HBox(15);
                card.getStyleClass().add("card");
                card.setPadding(new Insets(15));
                card.setAlignment(Pos.CENTER_LEFT);
                card.setCursor(Cursor.HAND);
                card.setStyle("-fx-background-color: #2d3436; -fx-background-radius: 10;");
                card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #353b48; -fx-background-radius: 10;"));
                card.setOnMouseExited(e -> card.setStyle("-fx-background-color: #2d3436; -fx-background-radius: 10;"));

                Label avatar = new Label("👤");
                avatar.setStyle("-fx-font-size: 30px; -fx-text-fill: #0084ff; -fx-background-color: #1e272e; -fx-background-radius: 50; -fx-padding: 10;");

                VBox info = new VBox(5);
                HBox topRow = new HBox(10);
                topRow.setAlignment(Pos.CENTER_LEFT);
                Label nameLbl = new Label(name);
                nameLbl.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16px;");
                
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                
                Label dateLbl = new Label(lastDate);
                dateLbl.setStyle("-fx-text-fill: #636e72; -fx-font-size: 11px;");
                topRow.getChildren().addAll(nameLbl, spacer, dateLbl);

                String preview = "voice".equals(lastType) ? "🎤 Message vocal" : lastContent;
                if (preview.length() > 50) preview = preview.substring(0, 47) + "...";
                Label previewLbl = new Label(preview);
                previewLbl.setStyle("-fx-text-fill: #b2bec3; -fx-font-size: 13px;");

                info.getChildren().addAll(topRow, previewLbl);
                HBox.setHgrow(info, Priority.ALWAYS);

                card.getChildren().addAll(avatar, info);

                if (unreadCount > 0) {
                    Label badge = new Label(String.valueOf(unreadCount));
                    badge.setStyle("-fx-background-color: #ff4757; -fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 15; -fx-padding: 3 8;");
                    card.getChildren().add(badge);
                }

                card.setOnMouseClicked(e -> {
                    openChat(otherUserId, name, "Conversation directe");
                    showSection("Inbox"); // Refresh
                });

                convList.getChildren().add(card);
            }
        }

        ScrollPane scroll = new ScrollPane(convList);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        root.getChildren().addAll(title, scroll);
        return root;
    }

    private void playVoice(String base64Data) {
        try {
            String base64 = base64Data.contains(",") ? base64Data.split(",")[1] : base64Data;
            byte[] audioData = Base64.getDecoder().decode(base64);
            
            // On vérifie si c'est un format WAV valide (commence par 'RIFF')
            if (audioData.length > 44 && new String(audioData, 0, 4).equals("RIFF")) {
                InputStream is = new ByteArrayInputStream(audioData);
                AudioInputStream ais = AudioSystem.getAudioInputStream(is);
                Clip clip = AudioSystem.getClip();
                clip.open(ais);
                clip.start();
            } else {
                // Fallback : lecture en tant que PCM brut (format actuel : 44.1kHz, 16-bit, Mono, Little Endian)
                playRawAudio(audioData, 44100, 16, false);
            }
        } catch (Exception e) { 
            e.printStackTrace();
            // Second fallback : ancien format (16kHz, 8-bit)
            try {
                String base64 = base64Data.contains(",") ? base64Data.split(",")[1] : base64Data;
                byte[] audioData = Base64.getDecoder().decode(base64);
                playRawAudio(audioData, 16000, 8, true);
            } catch (Exception ex) { ex.printStackTrace(); }
        }
    }

    private void playRawAudio(byte[] audioData, float sampleRate, int sampleSize, boolean bigEndian) throws Exception {
        AudioFormat format = new AudioFormat(sampleRate, sampleSize, 1, true, bigEndian);
        AudioInputStream ais = new AudioInputStream(new ByteArrayInputStream(audioData), format, audioData.length / format.getFrameSize());
        Clip clip = AudioSystem.getClip();
        clip.open(ais);
        clip.start();
    }

    private void showCompareDialog(Produit p1) {
          List<Produit> others = produitService.afficherAll().stream()
                  .filter(p -> p.getId() != p1.getId())
                  .collect(Collectors.toList());

          if (others.isEmpty()) {
              new Alert(Alert.AlertType.WARNING, "Pas d'autre produit pour comparer.").show();
              return;
          }

          ChoiceDialog<Produit> dialog = new ChoiceDialog<>(others.get(0), others);
          dialog.setTitle("Comparer avec...");
          dialog.setHeaderText("Choisissez un produit pour comparer avec " + p1.getName());
          dialog.setContentText("Produit :");

          dialog.showAndWait().ifPresent(p2 -> {
              String result = aiService.compareProducts(p1, p2);
              
              Dialog<Void> resultDialog = new Dialog<>();
              resultDialog.setTitle("Verdict IA : " + p1.getName() + " vs " + p2.getName());
              resultDialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
              resultDialog.getDialogPane().setPrefSize(500, 400);
              
              TextArea resultArea = new TextArea(result);
              resultArea.setEditable(false);
              resultArea.setWrapText(true);
              resultArea.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 14px; -fx-text-fill: black; -fx-control-inner-background: white;");
              
              resultDialog.getDialogPane().setContent(resultArea);
              resultDialog.show();
          });
      }

      private void showChatbotDialog() {
         Dialog<Void> dialog = new Dialog<>();
         dialog.setTitle("Assistant LOBBY.GG (AI)");
         dialog.getDialogPane().getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());
         dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

         VBox chatBox = new VBox(10);
         chatBox.setPadding(new Insets(15));
         chatBox.setPrefWidth(450);

         TextArea history = new TextArea("AI: Bonjour ! Je suis votre assistant marketplace. Comment puis-je vous aider ?\n");
          history.setEditable(false);
          history.setWrapText(true);
          history.setPrefHeight(350);
          history.setStyle("-fx-control-inner-background: white; -fx-text-fill: black; -fx-font-family: 'Segoe UI';");

          TextField input = new TextField();
          input.setPromptText("Posez votre question...");
          input.setStyle("-fx-text-fill: black; -fx-background-color: white; -fx-prompt-text-fill: gray;");
          
          input.setOnAction(e -> {
             String userMsg = input.getText().trim();
             if (userMsg.isEmpty()) return;
             
             history.appendText("\nMoi: " + userMsg + "\n");
             input.clear();
             input.setDisable(true);
             history.appendText("AI: En train de réfléchir...\n");
             
             // Utiliser un thread séparé pour ne pas bloquer l'UI
             new Thread(() -> {
                 String aiMsg = aiService.getChatbotResponse(userMsg);
                 Platform.runLater(() -> {
                     // Supprimer le message "En train de réfléchir..."
                     String currentText = history.getText();
                     int lastThinking = currentText.lastIndexOf("AI: En train de réfléchir...");
                     if (lastThinking != -1) {
                         history.setText(currentText.substring(0, lastThinking));
                     }
                     history.appendText("AI: " + aiMsg + "\n");
                     input.setDisable(false);
                     input.requestFocus();
                 });
             }).start();
         });

         Label chatTitle = new Label("Chatbot Marketplace");
         chatTitle.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
         chatBox.getChildren().addAll(chatTitle, history, input);
         dialog.getDialogPane().setContent(chatBox);
         dialog.show();
     }

    private Node createTournamentView() {
        VBox root = new VBox(24);
        root.setPadding(new Insets(30));
        root.getStyleClass().add("section-container");

        List<Tournament> tournaments = tournamentService.getAllTournamentsForUser(currentUser.getId());
        List<TournamentParticipation> myParticipations = tournamentService.getParticipationsByUser(currentUser.getId());
        long openCount = tournaments.stream().filter(Tournament::isOpen).count();
        long ongoingCount = tournaments.stream().filter(Tournament::isOngoing).count();
        long joinedCount = tournaments.stream().filter(Tournament::isJoined).count();

        VBox hero = new VBox(10);
        hero.getStyleClass().add("hero-card");
        Label title = new Label("Tournament Arena");
        title.getStyleClass().add("hero-title");
        Label subtitle = new Label("Join open events, track participant counts live, and manage your registrations without leaving the page.");
        subtitle.getStyleClass().add("hero-description");
        subtitle.setWrapText(true);
        hero.getChildren().addAll(title, subtitle);

        HBox actionRow = new HBox(12);
        actionRow.setAlignment(Pos.CENTER_LEFT);
        Button refreshBtn = new Button("Refresh");
        refreshBtn.getStyleClass().add("secondary-button");
        refreshBtn.setOnAction(e -> showSection("Tournoit"));
        Button assistantBtn = new Button("Tournament Assistant");
        assistantBtn.getStyleClass().add("primary-button");
        assistantBtn.setOnAction(e -> showTournamentAssistantDialog());
        actionRow.getChildren().addAll(refreshBtn, assistantBtn);

        Node metrics = createMetricsRow(
                createMetricCard("Open", String.valueOf(openCount), "Ready to join"),
                createMetricCard("Joined", String.valueOf(joinedCount), "Your active registrations"),
                createMetricCard("Live", String.valueOf(ongoingCount), "Tournaments in progress")
        );

        VBox participationsPanel = createMyParticipationsPanel(tournaments, myParticipations);

        VBox list = new VBox(16);
        if (tournaments.isEmpty()) {
            Label empty = new Label("No tournaments available right now.");
            empty.getStyleClass().add("hero-description");
            list.getChildren().add(empty);
        } else {
            for (Tournament tournament : tournaments) {
                list.getChildren().add(createTournamentCard(tournament));
            }
        }

        root.getChildren().addAll(hero, actionRow, metrics, participationsPanel, list);
        return root;
    }

    private VBox createMyParticipationsPanel(List<Tournament> tournaments, List<TournamentParticipation> participations) {
        VBox panel = new VBox(12);
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-padding: 20; -fx-border-color: #dfe6e9; -fx-border-radius: 16;");

        Label title = new Label("My Participations");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2d3436;");
        panel.getChildren().add(title);

        if (participations.isEmpty()) {
            Label empty = new Label("You have not joined any tournaments yet.");
            empty.setStyle("-fx-text-fill: #636e72;");
            panel.getChildren().add(empty);
            return panel;
        }

        Map<Integer, Tournament> tournamentById = tournaments.stream()
                .collect(Collectors.toMap(Tournament::getId, tournament -> tournament, (left, right) -> left));

        for (TournamentParticipation participation : participations) {
            Tournament tournament = tournamentById.get(participation.getTournamentId());
            if (tournament == null) {
                continue;
            }

            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 12; -fx-background-radius: 10;");

            VBox info = new VBox(4);
            Label tournamentName = new Label(tournament.getTitle());
            tournamentName.setStyle("-fx-font-weight: bold; -fx-text-fill: #2d3436;");
            Label meta = new Label(tournament.getStatus() + " • " + tournament.getCurrentPlayers() + "/" + tournament.getMaxPlayers()
                    + " players • joined "
                    + (participation.getRegistrationDate() != null ? participation.getRegistrationDate().toString().replace('T', ' ') : ""));
            meta.setStyle("-fx-text-fill: #636e72; -fx-font-size: 11px;");
            info.getChildren().addAll(tournamentName, meta);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button goBtn = new Button("View");
            goBtn.getStyleClass().add("secondary-button");
            goBtn.setOnAction(e -> showSection("Tournoit"));

            Button leaveBtn = new Button("Leave");
            leaveBtn.getStyleClass().add("primary-button");
            boolean leaveAllowed = "OPEN".equals(tournament.getStatus()) || "FULL".equals(tournament.getStatus());
            leaveBtn.setDisable(!leaveAllowed);
            leaveBtn.setOnAction(e -> handleTournamentLeave(tournament.getId()));

            row.getChildren().addAll(info, spacer, goBtn, leaveBtn);
            panel.getChildren().add(row);
        }

        return panel;
    }

    private VBox createTournamentCard(Tournament tournament) {
        VBox card = new VBox(14);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-padding: 20; -fx-border-color: #dfe6e9; -fx-border-radius: 16;");

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(4);
        Label title = new Label(tournament.getTitle());
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2d3436;");
        Label game = new Label(tournament.getGame() + " • " + tournament.getMode());
        game.setStyle("-fx-text-fill: #636e72; -fx-font-size: 12px;");
        titleBox.getChildren().addAll(title, game);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label status = new Label(tournament.getStatus());
        String statusStyle = switch (tournament.getStatus()) {
            case "OPEN" -> "#00b894";
            case "FULL" -> "#e17055";
            case "ONGOING" -> "#0984e3";
            case "FINISHED" -> "#636e72";
            default -> "#6c5ce7";
        };
        status.setStyle("-fx-background-color: " + statusStyle + "; -fx-text-fill: white; -fx-padding: 6 12; -fx-background-radius: 999;");

        header.getChildren().addAll(titleBox, spacer, status);

        Label description = new Label(tournament.getDescription() == null || tournament.getDescription().isBlank()
                ? "No tournament description yet."
                : tournament.getDescription());
        description.setWrapText(true);
        description.setStyle("-fx-text-fill: #2d3436;");

        HBox stats = new HBox(24);
        stats.getChildren().addAll(
                createTournamentInfo("Players", tournament.getCurrentPlayers() + "/" + tournament.getMaxPlayers()),
                createTournamentInfo("Start", tournament.getStartDate() != null ? tournament.getStartDate().toString().replace('T', ' ') : "TBD"),
                createTournamentInfo("End", tournament.getEndDate() != null ? tournament.getEndDate().toString() : "TBD")
        );

        Label participantsLabel = new Label(buildParticipantSummary(tournament));
        participantsLabel.setWrapText(true);
        participantsLabel.setStyle("-fx-text-fill: #636e72; -fx-font-size: 12px;");

        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_LEFT);
        Button joinBtn = new Button("JOIN");
        joinBtn.getStyleClass().add("primary-button");
        joinBtn.setDisable(!tournament.isOpen() || tournament.isJoined() || tournament.getCurrentPlayers() >= tournament.getMaxPlayers());
        joinBtn.setOnAction(e -> handleTournamentJoin(tournament.getId()));

        Button leaveBtn = new Button("LEAVE");
        leaveBtn.getStyleClass().add("secondary-button");
        boolean leaveAllowed = tournament.isJoined() && ("OPEN".equals(tournament.getStatus()) || "FULL".equals(tournament.getStatus()));
        leaveBtn.setDisable(!leaveAllowed);
        leaveBtn.setOnAction(e -> handleTournamentLeave(tournament.getId()));

        Label helper = new Label(tournament.isJoined()
                ? "You are registered."
                : tournament.isFull() ? "Tournament is full." : tournament.isFinished() ? "Tournament finished." : "Registration open.");
        helper.setStyle("-fx-text-fill: #636e72; -fx-font-size: 12px;");

        actions.getChildren().addAll(joinBtn, leaveBtn, helper);
        card.getChildren().addAll(header, description, stats, participantsLabel, actions);
        return card;
    }

    private VBox createTournamentInfo(String labelText, String valueText) {
        VBox box = new VBox(4);
        Label label = new Label(labelText);
        label.setStyle("-fx-text-fill: #636e72; -fx-font-size: 11px;");
        Label value = new Label(valueText);
        value.setStyle("-fx-text-fill: #2d3436; -fx-font-weight: bold;");
        box.getChildren().addAll(label, value);
        return box;
    }

    private String buildParticipantSummary(Tournament tournament) {
        List<TournamentParticipation> participants = tournamentService.getParticipants(tournament.getId());
        if (participants.isEmpty()) {
            return "Participants: none yet.";
        }
        String preview = participants.stream()
                .limit(6)
                .map(TournamentParticipation::getDisplayName)
                .collect(Collectors.joining(", "));
        if (participants.size() > 6) {
            preview += " ...";
        }
        return "Participants: " + preview;
    }

    private void handleTournamentJoin(int tournamentId) {
        TournamentActionResult result = tournamentService.joinTournament(tournamentId, currentUser.getId());
        Alert.AlertType type = result.isSuccess() ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR;
        new Alert(type, result.getMessage()).show();
        showSection("Tournoit");
    }

    private void handleTournamentLeave(int tournamentId) {
        TournamentActionResult result = tournamentService.leaveTournament(tournamentId, currentUser.getId());
        Alert.AlertType type = result.isSuccess() ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR;
        new Alert(type, result.getMessage()).show();
        showSection("Tournoit");
    }

    private void showTournamentAssistantDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Tournament Assistant");
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        VBox chatBox = new VBox(10);
        chatBox.setPadding(new Insets(15));
        chatBox.setPrefWidth(460);

        TextArea history = new TextArea("Assistant: Ask me about joining, leaving, tournament status, participants, or recommendations.\n");
        history.setEditable(false);
        history.setWrapText(true);
        history.setPrefHeight(360);

        TextField input = new TextField();
        input.setPromptText("Ask a tournament question...");
        input.setOnAction(e -> {
            String userMsg = input.getText().trim();
            if (userMsg.isEmpty()) {
                return;
            }
            history.appendText("\nYou: " + userMsg + "\n");
            input.clear();
            String response = tournamentChatbotService.getResponse(userMsg, currentUser.getId());
            history.appendText("Assistant: " + response + "\n");
        });

        chatBox.getChildren().addAll(new Label("Tournament-only support"), history, input);
        dialog.getDialogPane().setContent(chatBox);
        dialog.show();
    }

    private void showSellProductDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ClientMarketplace.fxml"));
            Node view = loader.load();
            org.example.controller.ClientMarketplaceController controller = loader.getController();
            controller.setUser(currentUser);
            
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Mettre en vente");
            dialog.getDialogPane().getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());
            dialog.getDialogPane().getStyleClass().add("dialog-pane");
            
            dialog.getDialogPane().setContent(view);
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            dialog.showAndWait();
        } catch (IOException e) { e.printStackTrace(); }
    }

    private Node createSponsoringView() {
        try {
            String fxmlPath = "sponsor".equals(currentUser.getRole()) ? "/fxml/SponsorOffers.fxml" : "/fxml/ClientSponsorship.fxml";
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node view = loader.load();
            
            if ("sponsor".equals(currentUser.getRole())) {
                org.example.controller.SponsorOffersController controller = loader.getController();
                controller.setCurrentUser(currentUser);
            } else {
                org.example.controller.ClientSponsorshipController controller = loader.getController();
                controller.setCurrentUser(currentUser);
            }
            return view;
        } catch (IOException e) {
            e.printStackTrace();
            return new Label("Erreur lors du chargement du Sponsoring : " + e.getMessage());
        }
    }

    private VBox createHeroCard(String title, String description) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("hero-title");
        titleLabel.setWrapText(true);

        Label descriptionLabel = new Label(description);
        descriptionLabel.getStyleClass().add("hero-description");
        descriptionLabel.setWrapText(true);

        VBox hero = new VBox(10, titleLabel, descriptionLabel);
        hero.getStyleClass().add("hero-card");
        return hero;
    }

    private HBox createMetricsRow(VBox... cards) {
        HBox row = new HBox(16, cards);
        row.getStyleClass().add("metrics-row");
        for (VBox card : cards) {
            HBox.setHgrow(card, Priority.ALWAYS);
            card.setMaxWidth(Double.MAX_VALUE);
        }
        return row;
    }

    private VBox createMetricCard(String title, String value, String hint) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("metric-title");

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("metric-value");
        valueLabel.setWrapText(true);

        Label hintLabel = new Label(hint);
        hintLabel.getStyleClass().add("metric-hint");
        hintLabel.setWrapText(true);

        VBox card = new VBox(10, titleLabel, valueLabel, hintLabel);
        card.getStyleClass().add("metric-card");
        return card;
    }

    private String safeValue(String value) {
        return value == null || value.isBlank() ? "Non renseigne" : value;
    }

    public void logout() {
        currentUser = null;
        navigationButtons.clear();
        scene.setRoot(createAuthRoot());
        primaryStage.setTitle("Violet Auth Desktop");
        showMode(LOGIN);
        loginEmailField.clear();
        loginPasswordField.clear();
        signupNameField.clear();
        signupUsernameField.clear();
        signupEmailField.clear();
        signupTelephoneField.clear();
        signupDateNaissancePicker.setValue(null);
        signupRoleComboBox.setValue("client");
        signupBioArea.clear();
        signupPasswordField.clear();
        signupConfirmPasswordField.clear();
    }

    private void showMode(String mode) {
        boolean isLogin = LOGIN.equals(mode);

        loginForm.setVisible(isLogin);
        loginForm.setManaged(isLogin);
        signupForm.setVisible(!isLogin);
        signupForm.setManaged(!isLogin);

        loginTabButton.getStyleClass().remove("active");
        signupTabButton.getStyleClass().remove("active");

        if (isLogin) {
            loginTabButton.getStyleClass().add("active");
        } else {
            signupTabButton.getStyleClass().add("active");
        }
    }
}
