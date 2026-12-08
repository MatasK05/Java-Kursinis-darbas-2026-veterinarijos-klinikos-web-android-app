package com.mkam.kursinis;

import static com.mkam.kursinis.Utils.PETS_URL;
import static com.mkam.kursinis.Utils.RESERVATIONS_URL;
import static com.mkam.kursinis.Utils.SERVICES_URL;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.mkam.kursinis.model.Pet;
import com.mkam.kursinis.model.ServiceItem;
import com.mkam.kursinis.model.Slot;
import com.mkam.kursinis.model.Reservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

//service details, free times of the chosen day and booking
public class ServiceActivity extends BaseActivity {
    private long serviceId;
    private ServiceItem service;
    private Slot chosenSlot;
    private View chosenCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        serviceId = getIntent().getLongExtra("serviceId", 0);
        setScreen(R.layout.activity_service, "Paslauga", null);
        if (!requireLogin()) return;
        setText(R.id.dateField, LocalDate.now().plusDays(1).toString());
        loadService();
        loadPets();
    }

    private void loadService() {
        Utils.request(this, SERVICES_URL + serviceId, null, "GET", response -> {
            service = Utils.GSON.fromJson(response, ServiceItem.class);
            setHeader(service.name, service.companyName);
            setText(R.id.priceText, String.format(Locale.ROOT, "%.2f €", service.price));
            String rating = service.ratingCount == 0 ? "dar nevertinta" : String.format(Locale.ROOT, "★ %.1f iš %d atsiliepimų", service.rating, service.ratingCount);
            setText(R.id.detailsText, service.typeLabel + " · " + service.durationMinutes + " min.\n"
                    + service.locationLabel + " · " + service.city + "\n"
                    + "Gyvūnai: " + String.join(", ", service.species) + "\n"
                    + "Dydžiai: " + String.join(", ", service.sizes) + "\n" + rating);
            setText(R.id.descriptionText, service.description);
            loadSlots(null);
        });
    }

    private void loadPets() {
        Utils.request(this, PETS_URL, null, "GET", response -> {
            List<Pet> pets = Utils.GSON.fromJson(response, new TypeToken<List<Pet>>() {}.getType());
            ArrayAdapter<Pet> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, pets);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            ((Spinner) findViewById(R.id.petSpinner)).setAdapter(adapter);
            if (pets.isEmpty()) Utils.toast(this, "Pirmiausia pridėkite gyvūną skiltyje „Mano gyvūnai“.");
        });
    }

    public void loadSlots(View view) {
        String date = text(R.id.dateField);
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            Utils.toast(this, "Data turi būti yyyy-MM-dd.");
            return;
        }
        chosenSlot = null;
        findViewById(R.id.bookButton).setEnabled(false);
        Utils.request(this, SERVICES_URL + serviceId + "/slots?date=" + date, null, "GET", response -> {
            List<Slot> slots = Utils.GSON.fromJson(response, new TypeToken<List<Slot>>() {}.getType());
            showSlots(slots);
        });
    }

    private void showSlots(List<Slot> slots) {
        LinearLayout list = findViewById(R.id.slotList);
        list.removeAllViews();
        setText(R.id.slotHint, slots.isEmpty() ? "Šią dieną laisvų laikų nėra. Pabandykite kitą dieną." : "Pasirinkite laisvą laiką:");
        for (Slot slot : slots) {
            String title = Utils.time(slot.start.substring(11)) + " – " + Utils.time(slot.end.substring(11));
            Cards.add(list, title, "vietų: " + slot.freePlaces, slot.employeeName, false, v -> chooseSlot(slot, v));
        }
    }

    private void chooseSlot(Slot slot, View card) {
        if (chosenCard != null) chosenCard.setBackgroundResource(R.drawable.card);
        card.setBackgroundResource(R.drawable.card_unread);
        chosenCard = card;
        chosenSlot = slot;
        Button book = findViewById(R.id.bookButton);
        book.setEnabled(true);
        book.setText("Rezervuoti " + Utils.date(slot.start));
    }

    public void book(View view) {
        Pet pet = (Pet) ((Spinner) findViewById(R.id.petSpinner)).getSelectedItem();
        if (pet == null || chosenSlot == null) {
            Utils.toast(this, "Pasirinkite gyvūną ir laiką.");
            return;
        }
        JsonObject json = new JsonObject();
        json.addProperty("petId", pet.id);
        json.addProperty("serviceId", serviceId);
        json.addProperty("employeeId", chosenSlot.employeeId);
        json.addProperty("start", chosenSlot.start);
        json.addProperty("notes", text(R.id.notesField));
        Utils.request(this, RESERVATIONS_URL, Utils.GSON.toJson(json), "POST", response -> {
            Reservation reservation = Utils.GSON.fromJson(response, Reservation.class);
            Utils.toast(this, "Rezervacija išsiųsta. Laukite patvirtinimo.");
            Intent intent = new Intent(this, ReservationActivity.class);
            intent.putExtra("reservationId", reservation.id);
            startActivity(intent);
            finish();
        });
    }

    public void openCompany(View view) {
        if (service == null) return;
        Intent intent = new Intent(this, CompanyActivity.class);
        intent.putExtra("companyId", service.companyId);
        startActivity(intent);
    }
}
