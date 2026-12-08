package com.mkam.kursinis;

import static com.mkam.kursinis.Utils.REGISTER_URL;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.google.gson.JsonObject;
import com.mkam.kursinis.model.LoginResponse;

//new pet owner account, after it the user is logged in
public class RegisterActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_register, "Registracija", "Gyvūno savininko paskyra");
    }

    public void register(View view) {
        JsonObject json = new JsonObject();
        json.addProperty("username", text(R.id.usernameField));
        json.addProperty("password", text(R.id.passwordField));
        json.addProperty("name", text(R.id.nameField));
        json.addProperty("surname", text(R.id.surnameField));
        json.addProperty("email", text(R.id.emailField));
        json.addProperty("phoneNumber", text(R.id.phoneField));
        json.addProperty("city", text(R.id.cityField));
        try {
            json.addProperty("latitude", number(R.id.latitudeField));
            json.addProperty("longitude", number(R.id.longitudeField));
        } catch (NumberFormatException e) {
            Utils.toast(this, "Koordinatės turi būti skaičiai, pvz., 54.6872.");
            return;
        }
        Utils.request(this, REGISTER_URL, Utils.GSON.toJson(json), "POST", response -> {
            LoginResponse answer = Utils.GSON.fromJson(response, LoginResponse.class);
            SessionManager.getInstance().setCurrentUser(new SessionUser(answer.token, answer.user));
            Utils.toast(this, "Paskyra sukurta.");
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private Double number(int fieldId) {
        String value = text(fieldId).replace(',', '.');
        return value.isEmpty() ? null : Double.parseDouble(value);
    }
}
