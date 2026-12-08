package com.mkam.kursinis;

import static com.mkam.kursinis.Utils.RESERVATIONS_URL;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.button.MaterialButton;
import com.google.gson.JsonObject;
import com.mkam.kursinis.model.Reservation;

//one reservation with the buttons that fit the role and status
public class ReservationActivity extends BaseActivity {
    private long reservationId;
    private Reservation reservation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        reservationId = getIntent().getLongExtra("reservationId", 0);
        setScreen(R.layout.activity_reservation, "Rezervacija #" + reservationId, null);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (requireLogin()) load();
    }

    private void load() {
        Utils.request(this, RESERVATIONS_URL + "/" + reservationId, null, "GET", response -> {
            reservation = Utils.GSON.fromJson(response, Reservation.class);
            show();
        });
    }

    private void show() {
        setHeader(reservation.serviceName, "Rezervacija #" + reservation.id);
        setText(R.id.statusText, reservation.statusLabel);
        String notes = reservation.notes == null || reservation.notes.isEmpty() ? "" : "\nPastabos: " + reservation.notes;
        setText(R.id.detailsText, "Laikas: " + Utils.date(reservation.start) + " – " + Utils.time(reservation.end.substring(11)) + "\n"
                + "Gyvūnas: " + reservation.petName + "\n"
                + "Savininkas: " + reservation.clientName + "\n"
                + "Prižiūrėtojas: " + reservation.employeeName + "\n"
                + "Teikėjas: " + reservation.companyName + notes);
        Button chat = findViewById(R.id.chatButton);
        chat.setText(reservation.unread > 0 ? "Pokalbis · " + reservation.unread + " naujos žinutės" : "Pokalbis");
        chat.setBackgroundTintList(getColorStateList(reservation.unread > 0 ? R.color.terracotta : R.color.teal));
        showStatusButtons();
    }

    //owner can only cancel, caretaker moves the work forward
    private void showStatusButtons() {
        LinearLayout buttons = findViewById(R.id.statusButtons);
        buttons.removeAllViews();
        String status = reservation.status;
        boolean active = "PENDING".equals(status) || "CONFIRMED".equals(status);
        if (session().isCaretaker()) {
            if ("PENDING".equals(status)) addButton(buttons, "Patvirtinti", () -> changeStatus("CONFIRMED"));
            if ("PENDING".equals(status)) addButton(buttons, "Atmesti", () -> confirm("Atmesti rezervaciją?", () -> changeStatus("REJECTED")));
            if ("CONFIRMED".equals(status)) addButton(buttons, "Pradėti paslaugą", () -> report("start"));
            if ("IN_PROGRESS".equals(status)) addButton(buttons, "Užbaigti paslaugą", () -> report("finish"));
        }
        if (active) addButton(buttons, "Atšaukti rezervaciją", () -> confirm("Atšaukti rezervaciją?", () -> changeStatus("CANCELLED")));
        boolean hasButtons = buttons.getChildCount() > 0;
        findViewById(R.id.actionsTitle).setVisibility(hasButtons ? View.VISIBLE : View.GONE);
    }

    private void addButton(LinearLayout container, String text, Runnable action) {
        //material button so it gets the app colours like buttons from xml
        Button button = new MaterialButton(this);
        button.setText(text);
        button.setOnClickListener(v -> action.run());
        container.addView(button);
    }

    private void confirm(String question, Runnable action) {
        new AlertDialog.Builder(this)
                .setTitle(question)
                .setPositiveButton("Taip", (dialog, which) -> action.run())
                .setNegativeButton("Ne", null)
                .show();
    }

    private void changeStatus(String status) {
        JsonObject json = new JsonObject();
        json.addProperty("status", status);
        Utils.request(this, RESERVATIONS_URL + "/" + reservationId + "/status", Utils.GSON.toJson(json), "PUT", response -> {
            reservation = Utils.GSON.fromJson(response, Reservation.class);
            Utils.toast(this, "Būsena pakeista: " + reservation.statusLabel);
            show();
        });
    }

    //start and finish also write the real time into the report
    private void report(String action) {
        Utils.request(this, RESERVATIONS_URL + "/" + reservationId + "/report/" + action, null, "POST", response -> {
            Utils.toast(this, "start".equals(action) ? "Paslauga pradėta." : "Paslauga užbaigta.");
            load();
        });
    }

    public void openChat(View view) {
        open(ChatActivity.class);
    }

    public void openReport(View view) {
        open(ReportActivity.class);
    }

    public void openReview(View view) {
        open(ReviewActivity.class);
    }

    public void openCompany(View view) {
        if (reservation == null) return;
        Intent intent = new Intent(this, CompanyActivity.class);
        intent.putExtra("companyId", reservation.companyId);
        startActivity(intent);
    }

    private void open(Class<?> screen) {
        if (reservation == null) return;
        Intent intent = new Intent(this, screen);
        intent.putExtra("reservationId", reservationId);
        intent.putExtra("status", reservation.status);
        startActivity(intent);
    }
}
