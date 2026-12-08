package com.mkam.kursinis;

import static com.mkam.kursinis.Utils.RESERVATIONS_URL;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.Spinner;

import com.google.gson.reflect.TypeToken;
import com.mkam.kursinis.model.Reservation;

import java.util.List;

//owner sees own reservations, caretaker sees assigned ones
public class ReservationsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireLogin()) return;
        String title = session().isOwner() ? "Mano rezervacijos" : "Mano darbai";
        setScreen(R.layout.activity_list, title, "Geltonos kortelės turi neperskaitytų žinučių");
        findViewById(R.id.topArea).setVisibility(View.VISIBLE);
        Spinner filter = findViewById(R.id.filterSpinner);
        Option.fill(this, filter, Options.statuses());
        filter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                load();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (SessionManager.getInstance().isLoggedIn()) load();
    }

    private void load() {
        String status = Option.selected((Spinner) findViewById(R.id.filterSpinner));
        String url = status == null ? RESERVATIONS_URL : RESERVATIONS_URL + "?status=" + status;
        Utils.request(this, url, null, "GET", response -> {
            List<Reservation> list = Utils.GSON.fromJson(response, new TypeToken<List<Reservation>>() {}.getType());
            show(list);
        });
    }

    private void show(List<Reservation> reservations) {
        LinearLayout list = findViewById(R.id.list);
        list.removeAllViews();
        if (reservations.isEmpty()) Cards.empty(list, "Rezervacijų nėra.");
        for (Reservation reservation : reservations) {
            String person = session().isOwner() ? "Prižiūrėtojas: " + reservation.employeeName : "Savininkas: " + reservation.clientName;
            String unread = reservation.unread > 0 ? "\n✉ Neperskaitytos žinutės: " + reservation.unread : "";
            String text = Utils.date(reservation.start) + " · " + reservation.petName + "\n"
                    + reservation.companyName + " · " + person + unread;
            Cards.add(list, reservation.serviceName, reservation.statusLabel, text, reservation.unread > 0, v -> {
                Intent intent = new Intent(this, ReservationActivity.class);
                intent.putExtra("reservationId", reservation.id);
                startActivity(intent);
            });
        }
    }
}
