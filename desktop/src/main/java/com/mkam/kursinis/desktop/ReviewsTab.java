package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.Company;
import com.mkam.kursinis.model.Review;
import com.mkam.kursinis.service.CompanyService;
import com.mkam.kursinis.service.RatingService;
import com.mkam.kursinis.service.ReviewService;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

//reviews of company reservations and the overall rating
public class ReviewsTab implements RefreshableTab {
    private final ReviewService reviews = new ReviewService();
    private final ComboBox<Company> company = new ComboBox<>();
    private final TableView<Review> table = new TableView<>();
    private final Label ratingLabel = new Label();
    private final Tab tab = new Tab("Atsiliepimai");

    public ReviewsTab() {
        company.setOnAction(event -> load());
        table.getColumns().add(Ui.column("Data", Review::getDateCreated, 130));
        table.getColumns().add(Ui.column("Rezervacija", Review::getReservation, 260));
        table.getColumns().add(Ui.column("Autorius", r -> r.getAuthor().getFullName(), 150));
        table.getColumns().add(Ui.column("Apie", r -> r.isAboutProvider() ? "Teikėją" : "Klientą", 80));
        table.getColumns().add(Ui.column("Įvertinimas", Review::getRating, 80));
        table.getColumns().add(Ui.column("Gyvūno elgesys", Review::getPetBehaviourRating, 100));
        table.getColumns().add(Ui.column("Komentaras", Review::getComment, 260));
        table.getColumns().add(Ui.column("Aktyvus", Review::isActive, 70));
        Button toggle = new Button("Paslėpti / rodyti (admin)");
        toggle.setVisible(Session.isAdmin());
        toggle.setManaged(Session.isAdmin());
        toggle.setOnAction(event -> {
            Review review = table.getSelectionModel().getSelectedItem();
            if (review == null) return;
            try {
                reviews.setActive(Session.getUser(), review.getId(), !review.isActive());
                load();
            } catch (RuntimeException error) {
                Ui.error(error);
            }
        });
        ratingLabel.getStyleClass().add("rating-chip");
        VBox top = new VBox(Ui.heading("Atsiliepimai", "Bendras įvertinimas skaičiuojamas tik iš aktyvių gyvūnų savininkų atsiliepimų."),
                Ui.toolbar(new Label("Įmonė:"), company, ratingLabel));
        BorderPane root = new BorderPane(table);
        root.setTop(top);
        root.setBottom(Ui.toolbar(toggle));
        tab.setContent(root);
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
            load();
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }

    private void load() {
        if (company.getValue() == null) return;
        try {
            Long id = company.getValue().getId();
            table.getItems().setAll(reviews.allForCompany(Session.getUser(), id));
            ratingLabel.setText("★ " + new RatingService().companyRating(id));
        } catch (RuntimeException error) {
            Ui.error(error);
        }
    }
}
