package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.Comment;
import com.mkam.kursinis.model.Company;
import com.mkam.kursinis.service.CommentService;
import com.mkam.kursinis.service.CommentService.CommentNode;
import com.mkam.kursinis.service.CompanyService;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

//public questions and answers on a provider profile, shown as a tree
public class CommentsTab implements RefreshableTab {
    private final CommentService comments = new CommentService();
    private final ComboBox<Company> company = new ComboBox<>();
    private final TreeView<Comment> tree = new TreeView<>();
    private final Tab tab = new Tab("Komentarai");

    public CommentsTab() {
        company.setPromptText("Įmonė");
        company.setOnAction(event -> loadTree());
        tree.setShowRoot(false);
        tree.setCellFactory(view -> new TreeCell<>() {
            @Override
            protected void updateItem(Comment comment, boolean empty) {
                super.updateItem(comment, empty);
                setText(null);
                if (empty || comment == null) {
                    setGraphic(null);
                    return;
                }
                setGraphic(card(comment));
            }
        });
        Button add = Ui.primary(new Button("Naujas komentaras"));
        Button reply = new Button("Atsakyti");
        Button edit = new Button("Redaguoti savo");
        Button remove = Ui.danger(new Button("Pašalinti (admin)"));
        remove.setVisible(Session.isAdmin());
        remove.setManaged(Session.isAdmin());
        add.setOnAction(event -> write(null));
        reply.setOnAction(event -> {
            Comment selected = selected();
            if (selected != null) write(selected);
        });
        edit.setOnAction(event -> {
            Comment selected = selected();
            if (selected == null) return;
            Ui.askText("Redagavimas", "Komentaro tekstas", selected.getText())
                    .ifPresent(text -> run(() -> comments.edit(Session.getUser(), selected.getId(), text)));
        });
        remove.setOnAction(event -> {
            Comment selected = selected();
            if (selected != null && Ui.confirm("Pašalinti netinkamą komentarą? Atsakymai liks matomi."))
                run(() -> comments.remove(Session.getUser(), selected.getId()));
        });
        VBox top = new VBox(Ui.heading("Vieši komentarai", "Klausimai ir atsakymai teikėjo profilyje. "
                + "Atsakymai rodomi po komentaru, į kurį atsakyta."), Ui.toolbar(new Label("Teikėjo profilis:"), company));
        BorderPane root = new BorderPane(tree);
        root.setTop(top);
        root.setBottom(Ui.toolbar(add, reply, edit, remove));
        tab.setContent(root);
    }

    //one comment as a small card: author, date and text
    private static VBox card(Comment comment) {
        String edited = comment.isEdited() ? " · redaguota" : "";
        Label author = new Label(comment.getAuthor().getFullName());
        Label date = new Label(Ui.text(comment.getDateCreated()) + edited);
        Label text = new Label(comment.getVisibleText());
        author.getStyleClass().add("comment-author");
        date.getStyleClass().add("hint");
        text.setWrapText(true);
        text.setMaxWidth(700);
        if (comment.isRemoved()) text.getStyleClass().add("comment-removed");
        VBox card = new VBox(2, new HBox(8, author, date), text);
        card.getStyleClass().add("comment-card");
        return card;
    }

    @Override
    public Tab getTab() {
        return tab;
    }

    @Override
    public void refresh() {
        try {
            Company selected = company.getValue();
            company.getItems().setAll(new CompanyService().companiesFor(Session.getUser()));
            for (Company item : company.getItems()) {
                if (selected != null && item.getId().equals(selected.getId())) company.setValue(item);
            }
            if (company.getValue() == null && !company.getItems().isEmpty()) company.getSelectionModel().selectFirst();
            loadTree();
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }

    private void loadTree() {
        TreeItem<Comment> root = new TreeItem<>();
        if (company.getValue() != null) {
            for (CommentNode node : comments.tree(company.getValue().getId())) root.getChildren().add(toItem(node));
        }
        tree.setRoot(root);
    }

    //recursion: every answer becomes a child item
    private TreeItem<Comment> toItem(CommentNode node) {
        TreeItem<Comment> item = new TreeItem<>(node.comment());
        item.setExpanded(true);
        for (CommentNode reply : node.replies()) item.getChildren().add(toItem(reply));
        return item;
    }

    private void write(Comment parent) {
        if (company.getValue() == null) return;
        String header = parent == null ? "Viešas komentaras ar klausimas" : "Atsakymas į: " + parent.getVisibleText();
        Ui.askText("Komentaras", header, "").ifPresent(text -> run(() ->
                comments.add(Session.getUser(), company.getValue().getId(), parent == null ? null : parent.getId(), text)));
    }

    private Comment selected() {
        TreeItem<Comment> item = tree.getSelectionModel().getSelectedItem();
        if (item == null) {
            Ui.info("Pasirinkite komentarą medyje.");
            return null;
        }
        return item.getValue();
    }

    private void run(Runnable action) {
        try {
            action.run();
            loadTree();
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }
}
