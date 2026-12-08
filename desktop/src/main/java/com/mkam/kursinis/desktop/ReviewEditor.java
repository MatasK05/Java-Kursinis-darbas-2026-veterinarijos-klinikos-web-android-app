package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.Review;
import com.mkam.kursinis.service.DataStore;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;

//admin can correct or hide a review, new ones are written by participants
public final class ReviewEditor {
    private ReviewEditor() {
    }

    public static boolean open(Review review, boolean readOnly) {
        FormDialog form = new FormDialog("Atsiliepimas", readOnly);
        form.add("Rezervacija", new Label(review.getReservation().toString()));
        form.add("Autorius", new Label(review.getAuthor().toString()));
        Spinner<Integer> rating = form.add("Įvertinimas (1-5)", new Spinner<>(1, 5, review.getRating()));
        Label pet = form.add("Gyvūno elgesys", new Label(Ui.text(review.getPetBehaviourRating())));
        pet.setDisable(true);
        TextArea comment = form.add("Komentaras", new TextArea(review.getComment()));
        comment.setPrefRowCount(3);
        CheckBox active = form.add("Aktyvus", new CheckBox("skaičiuojamas į bendrą įvertinimą"));
        active.setSelected(review.isActive());
        return form.show(() -> {
            review.setRating(rating.getValue());
            review.setComment(comment.getText());
            review.setActive(active.isSelected());
            new DataStore().save(review);
        });
    }
}
