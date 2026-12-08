package com.mkam.kursinis;

import static com.mkam.kursinis.Utils.RESERVATIONS_URL;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import com.google.gson.reflect.TypeToken;
import com.mkam.kursinis.model.Reservation;

import java.util.List;

//home screen, the menu depends on the role
public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_main, getString(R.string.app_name), null);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (!SessionManager.getInstance().isLoggedIn()) {
            openLogin();
            return;
        }
        setHeader(getString(R.string.app_name), session().getUser().roleLabel);
        setText(R.id.greeting, "Labas, " + session().getUser().name + "!");
        loadUnread();
    }

    //count unread messages for the reservations card
    private void loadUnread() {
        Utils.request(this, RESERVATIONS_URL, null, "GET", response -> {
            List<Reservation> list = Utils.GSON.fromJson(response, new TypeToken<List<Reservation>>() {}.getType());
            long unread = 0;
            int active = 0;
            for (Reservation reservation : list) {
                unread += reservation.unread;
                if ("PENDING".equals(reservation.status) || "CONFIRMED".equals(reservation.status)
                        || "IN_PROGRESS".equals(reservation.status)) active++;
            }
            showMenu(unread, active);
        });
    }

    private void showMenu(long unread, int active) {
        LinearLayout menu = findViewById(R.id.menu);
        menu.removeAllViews();
        String reservationsText = active + " aktyvios" + (unread > 0 ? " · " + unread + " neperskaitytos žinutės" : "");
        if (session().isOwner()) {
            setText(R.id.roleHint, "Raskite paslaugą savo augintiniui, užsisakykite laiką ir sekite, kaip jam sekasi.");
            Cards.add(menu, "Ieškoti paslaugų", null, "Kirpimas, vedžiojimas, auklės, veterinarija ir kt.", false,
                    v -> open(SearchActivity.class));
            Cards.add(menu, "Mano rezervacijos", unread > 0 ? unread + " naujos" : null, reservationsText, unread > 0,
                    v -> open(ReservationsActivity.class));
            Cards.add(menu, "Mano gyvūnai", null, "Gyvūnų sąrašas, naujo gyvūno pridėjimas", false,
                    v -> open(PetsActivity.class));
        } else {
            setText(R.id.roleHint, "Čia matote jums priskirtas rezervacijas, pokalbius ir savo darbo grafiką.");
            Cards.add(menu, "Mano darbai", unread > 0 ? unread + " naujos" : null, reservationsText, unread > 0,
                    v -> open(ReservationsActivity.class));
            Cards.add(menu, "Darbo grafikas", null, "Darbo valandos, pertraukos, atostogos", false,
                    v -> open(ScheduleActivity.class));
        }
    }

    private void open(Class<?> screen) {
        startActivity(new Intent(this, screen));
    }

    public void logout(View view) {
        Utils.logout();
        openLogin();
    }

    private void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
