package org.example.controller;

import java.time.LocalDateTime;
import java.util.Optional;

import org.example.model.Comment;
import org.example.model.Post;
import org.example.service.BlogService;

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
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

public class BlogManagementController {

    @FXML private TableView<Post> postTable;
    @FXML private TableColumn<Post, Integer> postIdCol;
    @FXML private TableColumn<Post, String> postAuteurCol, postTitreCol, postContenuCol;
    @FXML private TableColumn<Post, LocalDateTime> postDateCol;
    @FXML private TableColumn<Post, Void> postActionsCol;

    @FXML private TableView<Comment> commentTable;
    @FXML private TableColumn<Comment, Integer> commIdCol;
    @FXML private TableColumn<Comment, String> commAuteurCol, commContenuCol;
    @FXML private TableColumn<Comment, Void> commActionsCol;

    private final BlogService blogService = new BlogService();

    @FXML
    public void initialize() {
        // Table Posts
        postIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        postAuteurCol.setCellValueFactory(new PropertyValueFactory<>("nomAuteur"));
        postTitreCol.setCellValueFactory(new PropertyValueFactory<>("titre"));
        postContenuCol.setCellValueFactory(new PropertyValueFactory<>("contenu"));
        postDateCol.setCellValueFactory(new PropertyValueFactory<>("dateCreation"));
        setupPostActions();

        // Table Commentaires
        commIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        commAuteurCol.setCellValueFactory(new PropertyValueFactory<>("nomAuteur"));
        commContenuCol.setCellValueFactory(new PropertyValueFactory<>("contenu"));
        setupCommentActions();

        loadPosts();
        loadComments();
    }

    @FXML
    private void loadPosts() {
        postTable.setItems(FXCollections.observableArrayList(blogService.getAllPosts()));
    }

    @FXML
    private void loadComments() {
        commentTable.setItems(FXCollections.observableArrayList(blogService.getAllComments()));
    }

    private void setupPostActions() {
        postActionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("Supprimer");
            private final Button editBtn = new Button("Modifier");
            private final HBox container = new HBox(10, editBtn, deleteBtn);

            {
                deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                editBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");

                deleteBtn.setOnAction(event -> {
                    Post p = getTableView().getItems().get(getIndex());
                    if (confirmDelete("Supprimer ce post et tous ses commentaires ?")) {
                        blogService.deletePostAdmin(p.getId());
                        loadPosts();
                        loadComments();
                    }
                });

                editBtn.setOnAction(event -> {
                    Post p = getTableView().getItems().get(getIndex());
                    showEditPostDialog(p);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : container);
            }
        });
    }

    private void setupCommentActions() {
        commActionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("Supprimer");
            private final Button editBtn = new Button("Modifier");
            private final HBox container = new HBox(10, editBtn, deleteBtn);

            {
                deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                editBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");

                deleteBtn.setOnAction(event -> {
                    Comment c = getTableView().getItems().get(getIndex());
                    if (confirmDelete("Supprimer ce commentaire ?")) {
                        blogService.deleteCommentAdmin(c.getId());
                        loadComments();
                    }
                });

                editBtn.setOnAction(event -> {
                    Comment c = getTableView().getItems().get(getIndex());
                    showEditCommentDialog(c);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : container);
            }
        });
    }

    private void showEditPostDialog(Post post) {
        Dialog<Post> dialog = new Dialog<>();
        dialog.setTitle("Modifier Post (Admin)");
        dialog.setHeaderText("Modification du post #" + post.getId());

        ButtonType saveButtonType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField titre = new TextField(post.getTitre());
        TextArea contenu = new TextArea(post.getContenu());
        contenu.setWrapText(true);

        grid.add(new Label("Titre:"), 0, 0);
        grid.add(titre, 1, 0);
        grid.add(new Label("Contenu:"), 0, 1);
        grid.add(contenu, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                post.setTitre(titre.getText());
                post.setContenu(contenu.getText());
                return post;
            }
            return null;
        });

        Optional<Post> result = dialog.showAndWait();
        result.ifPresent(p -> {
            if (blogService.updatePostAdmin(p)) {
                loadPosts();
            } else {
                showError("Erreur lors de la mise à jour du post.");
            }
        });
    }

    private void showEditCommentDialog(Comment comment) {
        TextInputDialog dialog = new TextInputDialog(comment.getContenu());
        dialog.setTitle("Modifier Commentaire (Admin)");
        dialog.setHeaderText("Modification du commentaire #" + comment.getId());
        dialog.setContentText("Nouveau contenu :");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newContent -> {
            if (blogService.updateCommentAdmin(comment.getId(), newContent)) {
                loadComments();
            } else {
                showError("Erreur lors de la mise à jour du commentaire.");
            }
        });
    }

    private boolean confirmDelete(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setTitle("Confirmation Admin");
        return alert.showAndWait().get() == ButtonType.YES;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.showAndWait();
    }
}
