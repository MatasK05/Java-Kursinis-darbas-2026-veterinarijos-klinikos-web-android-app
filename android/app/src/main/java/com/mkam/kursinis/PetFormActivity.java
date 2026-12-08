package com.mkam.kursinis;

import static com.mkam.kursinis.Utils.PETS_URL;

import android.os.Bundle;
import android.view.View;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;

import com.google.gson.JsonObject;
import com.mkam.kursinis.model.Pet;

//create a new pet or edit / delete an existing one
public class PetFormActivity extends BaseActivity {
    private Long petId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        petId = getIntent().hasExtra("petId") ? getIntent().getLongExtra("petId", 0) : null;
        setScreen(R.layout.activity_pet_form, petId == null ? "Naujas gyvūnas" : "Gyvūno duomenys", null);
        if (!requireLogin()) return;
        Option.fill(this, findViewById(R.id.speciesSpinner), Options.species(false));
        Option.fill(this, findViewById(R.id.sizeSpinner), Options.sizes(false));
        if (petId != null) load();
    }

    private void load() {
        findViewById(R.id.deleteButton).setVisibility(View.VISIBLE);
        Utils.request(this, PETS_URL + "/" + petId, null, "GET", response -> {
            Pet pet = Utils.GSON.fromJson(response, Pet.class);
            setText(R.id.nameField, pet.name);
            setText(R.id.breedField, pet.breed);
            setText(R.id.birthdayField, pet.birthday);
            Option.select(findViewById(R.id.speciesSpinner), pet.species);
            Option.select(findViewById(R.id.sizeSpinner), pet.size);
            setHeader("Gyvūno duomenys", pet.name);
        });
    }

    public void save(View view) {
        JsonObject json = new JsonObject();
        json.addProperty("name", text(R.id.nameField));
        json.addProperty("species", Option.selected((Spinner) findViewById(R.id.speciesSpinner)));
        json.addProperty("size", Option.selected((Spinner) findViewById(R.id.sizeSpinner)));
        json.addProperty("breed", text(R.id.breedField));
        String birthday = text(R.id.birthdayField);
        if (!birthday.isEmpty() && !birthday.matches("\\d{4}-\\d{2}-\\d{2}")) {
            Utils.toast(this, "Gimimo data turi būti yyyy-MM-dd, pvz., 2020-05-01.");
            return;
        }
        json.addProperty("birthday", birthday.isEmpty() ? null : birthday);
        String url = petId == null ? PETS_URL : PETS_URL + "/" + petId;
        Utils.request(this, url, Utils.GSON.toJson(json), petId == null ? "POST" : "PUT", response -> {
            Utils.toast(this, "Išsaugota.");
            finish();
        });
    }

    public void delete(View view) {
        new AlertDialog.Builder(this)
                .setTitle("Ištrinti gyvūną?")
                .setMessage("Gyvūno, kuris turi rezervacijų, ištrinti negalima.")
                .setPositiveButton("Ištrinti", (dialog, which) ->
                        Utils.request(this, PETS_URL + "/" + petId, null, "DELETE", response -> {
                            Utils.toast(this, "Gyvūnas ištrintas.");
                            finish();
                        }))
                .setNegativeButton("Atšaukti", null)
                .show();
    }
}
