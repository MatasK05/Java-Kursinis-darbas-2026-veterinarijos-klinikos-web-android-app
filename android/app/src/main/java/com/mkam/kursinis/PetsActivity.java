package com.mkam.kursinis;

import static com.mkam.kursinis.Utils.PETS_URL;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import com.google.gson.reflect.TypeToken;
import com.mkam.kursinis.model.Pet;

import java.util.List;

public class PetsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_list, "Mano gyvūnai", "Paspauskite gyvūną, kad jį redaguotumėte");
        Button add = findViewById(R.id.actionButton);
        add.setText("Pridėti gyvūną");
        add.setVisibility(View.VISIBLE);
        add.setOnClickListener(v -> startActivity(new Intent(this, PetFormActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!requireLogin()) return;
        Utils.request(this, PETS_URL, null, "GET", response -> {
            List<Pet> pets = Utils.GSON.fromJson(response, new TypeToken<List<Pet>>() {}.getType());
            showPets(pets);
        });
    }

    private void showPets(List<Pet> pets) {
        LinearLayout list = findViewById(R.id.list);
        list.removeAllViews();
        if (pets.isEmpty()) Cards.empty(list, "Gyvūnų dar nėra. Pridėkite pirmą, kad galėtumėte rezervuoti paslaugas.");
        for (Pet pet : pets) {
            String breed = pet.breed == null || pet.breed.isEmpty() ? "" : " · " + pet.breed;
            String birthday = pet.birthday == null ? "" : "\nGimęs " + pet.birthday;
            Cards.add(list, pet.name, pet.speciesLabel, pet.sizeLabel + breed + birthday, false, v -> {
                Intent intent = new Intent(this, PetFormActivity.class);
                intent.putExtra("petId", pet.id);
                startActivity(intent);
            });
        }
    }
}
