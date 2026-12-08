package com.mkam.kursinis;

import static com.mkam.kursinis.Utils.LOGIN_URL;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.google.gson.JsonObject;
import com.mkam.kursinis.model.LoginResponse;

public class LoginActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_login, null, null);
    }

    public void validateUser(View view) {
        String login = text(R.id.loginField);
        String password = text(R.id.passwordField);
        if (login.isEmpty() || password.isEmpty()) {
            Utils.toast(this, "Įveskite prisijungimo vardą ir slaptažodį.");
            return;
        }
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("username", login);
        jsonObject.addProperty("password", password);
        String info = Utils.GSON.toJson(jsonObject);
        Utils.request(this, LOGIN_URL, info, "POST", response -> {
            LoginResponse answer = Utils.GSON.fromJson(response, LoginResponse.class);
            SessionManager.getInstance().setCurrentUser(new SessionUser(answer.token, answer.user));
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    public void openRegister(View view) {
        startActivity(new Intent(this, RegisterActivity.class));
    }
}
