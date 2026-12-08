package com.mkam.kursinis;

import static com.mkam.kursinis.Utils.RESERVATIONS_URL;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RatingBar;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.mkam.kursinis.model.Review;

import java.util.List;

//owner rates the provider, caretaker rates the client and the pet
public class ReviewActivity extends BaseActivity {
    private long reservationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        reservationId = getIntent().getLongExtra("reservationId", 0);
        setScreen(R.layout.activity_review, "Atsiliepimai", "Rezervacija #" + reservationId);
        if (!requireLogin()) return;
        boolean caretaker = session().isCaretaker();
        setText(R.id.formTitle, caretaker ? "Kaip sekėsi su klientu?" : "Kaip jums patiko paslauga?");
        findViewById(R.id.petLabel).setVisibility(caretaker ? View.VISIBLE : View.GONE);
        findViewById(R.id.petRatingBar).setVisibility(caretaker ? View.VISIBLE : View.GONE);
        load();
    }

    private void load() {
        Utils.request(this, RESERVATIONS_URL + "/" + reservationId + "/reviews", null, "GET", response -> {
            List<Review> reviews = Utils.GSON.fromJson(response, new TypeToken<List<Review>>() {}.getType());
            show(reviews);
        });
    }

    //one review per participant, only after the work is done
    private void show(List<Review> reviews) {
        LinearLayout list = findViewById(R.id.list);
        list.removeAllViews();
        boolean alreadyReviewed = false;
        for (Review review : reviews) {
            if (review.authorId.equals(session().getUser().id)) alreadyReviewed = true;
            String pet = review.petBehaviourRating == null ? "" : "\nGyvūno elgesys: " + stars(review.petBehaviourRating);
            String about = review.aboutProvider ? "apie teikėją" : "apie klientą";
            Cards.add(list, review.authorName, stars(review.rating), about + " · " + Utils.date(review.created) + pet
                    + "\n" + (review.comment == null ? "" : review.comment), false, null);
        }
        boolean completed = "COMPLETED".equals(getIntent().getStringExtra("status"));
        boolean canWrite = completed && !alreadyReviewed;
        findViewById(R.id.form).setVisibility(canWrite ? View.VISIBLE : View.GONE);
        if (!completed) setText(R.id.formHint, "Atsiliepimą galėsite parašyti, kai paslauga bus įvykdyta.");
        else if (alreadyReviewed) setText(R.id.formHint, "Šiai rezervacijai atsiliepimą jau pateikėte. Ačiū!");
        else setText(R.id.formHint, "");
    }

    private String stars(int count) {
        StringBuilder text = new StringBuilder();
        for (int index = 0; index < 5; index++) text.append(index < count ? "★" : "☆");
        return text.toString();
    }

    public void send(View view) {
        JsonObject json = new JsonObject();
        json.addProperty("rating", Math.round(((RatingBar) findViewById(R.id.ratingBar)).getRating()));
        if (session().isCaretaker())
            json.addProperty("petBehaviourRating", Math.round(((RatingBar) findViewById(R.id.petRatingBar)).getRating()));
        json.addProperty("comment", text(R.id.commentField));
        Utils.request(this, RESERVATIONS_URL + "/" + reservationId + "/reviews", Utils.GSON.toJson(json), "POST", response -> {
            Utils.toast(this, "Ačiū už atsiliepimą!");
            load();
        });
    }
}
