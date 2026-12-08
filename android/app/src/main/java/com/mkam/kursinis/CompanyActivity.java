package com.mkam.kursinis;

import static com.mkam.kursinis.Utils.COMMENTS_URL;
import static com.mkam.kursinis.Utils.COMPANIES_URL;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.appcompat.app.AlertDialog;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.mkam.kursinis.model.Comment;
import com.mkam.kursinis.model.Company;
import com.mkam.kursinis.model.Review;
import com.mkam.kursinis.model.ServiceItem;

import java.util.List;
import java.util.Locale;

//provider profile: rating, services, reviews and the comment tree
public class CompanyActivity extends BaseActivity {
    private static final int INDENT_DP = 18;
    private long companyId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        companyId = getIntent().getLongExtra("companyId", 0);
        setScreen(R.layout.activity_company, "Teikėjas", null);
        if (!requireLogin()) return;
        loadCompany();
        loadComments();
    }

    private void loadCompany() {
        Utils.request(this, COMPANIES_URL + companyId, null, "GET", response -> {
            Company company = Utils.GSON.fromJson(response, Company.class);
            showCompany(company);
        });
    }

    private void showCompany(Company company) {
        setHeader(company.name, company.city);
        setText(R.id.ratingText, company.ratingCount == 0 ? "Dar neįvertinta"
                : String.format(Locale.ROOT, "★ %.1f · %d atsiliepimai", company.rating, company.ratingCount));
        setText(R.id.infoText, (company.description == null ? "" : company.description + "\n\n")
                + "Adresas: " + company.address + "\nTelefonas: " + company.phoneNumber + "\nSvetainė: " + company.webSite);
        LinearLayout services = findViewById(R.id.serviceList);
        services.removeAllViews();
        for (ServiceItem service : company.services) {
            Cards.add(services, service.name, String.format(Locale.ROOT, "%.2f €", service.price),
                    service.typeLabel + " · " + service.durationMinutes + " min.", false, v -> {
                        Intent intent = new Intent(this, ServiceActivity.class);
                        intent.putExtra("serviceId", service.id);
                        startActivity(intent);
                    });
        }
        LinearLayout reviews = findViewById(R.id.reviewList);
        reviews.removeAllViews();
        if (company.reviews.isEmpty()) Cards.empty(reviews, "Atsiliepimų dar nėra.");
        for (Review review : company.reviews) {
            Cards.add(reviews, review.authorName, review.rating + " ★", review.comment, false, null);
        }
    }

    private void loadComments() {
        Utils.request(this, COMPANIES_URL + companyId + "/comments", null, "GET", response -> {
            List<Comment> comments = Utils.GSON.fromJson(response, new TypeToken<List<Comment>>() {}.getType());
            LinearLayout list = findViewById(R.id.commentList);
            list.removeAllViews();
            if (comments.isEmpty()) Cards.empty(list, "Komentarų dar nėra. Užduokite pirmą klausimą.");
            for (Comment comment : comments) addComment(list, comment, 0);
        });
    }

    //recursion: answers are shown under the comment, moved to the right
    private void addComment(LinearLayout list, Comment comment, int level) {
        String edited = comment.edited ? " · redaguota" : "";
        View card = Cards.add(list, comment.authorName, null, comment.text + "\n" + Utils.date(comment.created) + edited, false,
                comment.removed ? null : v -> commentActions(comment));
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) card.getLayoutParams();
        params.setMarginStart(Math.round(level * INDENT_DP * getResources().getDisplayMetrics().density));
        card.setLayoutParams(params);
        if (comment.removed) card.setAlpha(0.6f);
        for (Comment reply : comment.replies) addComment(list, reply, level + 1);
    }

    private void commentActions(Comment comment) {
        boolean mine = comment.authorId.equals(session().getUser().id);
        String[] actions = mine ? new String[]{"Atsakyti", "Pataisyti"} : new String[]{"Atsakyti"};
        new AlertDialog.Builder(this)
                .setTitle(comment.authorName)
                .setItems(actions, (dialog, which) -> {
                    if (which == 0) write("Atsakymas", "", text -> send(COMPANIES_URL + companyId + "/comments", text, comment.id, "POST"));
                    else write("Pataisyti komentarą", comment.text, text -> send(COMMENTS_URL + comment.id, text, null, "PUT"));
                })
                .show();
    }

    public void newComment(View view) {
        write("Naujas klausimas", "", text -> send(COMPANIES_URL + companyId + "/comments", text, null, "POST"));
    }

    private interface TextAction {
        void run(String text);
    }

    private void write(String title, String initial, TextAction action) {
        EditText field = new EditText(this);
        field.setText(initial);
        field.setMinLines(2);
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(field)
                .setPositiveButton("Siųsti", (dialog, which) -> action.run(field.getText().toString()))
                .setNegativeButton("Atšaukti", null)
                .show();
    }

    private void send(String url, String text, Long parentId, String method) {
        JsonObject json = new JsonObject();
        json.addProperty("text", text);
        json.addProperty("parentId", parentId);
        Utils.request(this, url, Utils.GSON.toJson(json), method, response -> loadComments());
    }
}
