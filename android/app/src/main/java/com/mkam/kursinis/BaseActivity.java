package com.mkam.kursinis;

import android.content.Intent;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

//common part of every screen: layout, header and system bar padding
public abstract class BaseActivity extends AppCompatActivity {

    protected void setScreen(int layout, String title, String subtitle) {
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(layout);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        setHeader(title, subtitle);
    }

    protected void setHeader(String title, String subtitle) {
        TextView titleView = findViewById(R.id.headerTitle);
        TextView subtitleView = findViewById(R.id.headerSubtitle);
        if (titleView != null) titleView.setText(title);
        if (subtitleView != null) subtitleView.setText(subtitle == null ? "" : subtitle);
    }

    protected SessionUser session() {
        return SessionManager.getInstance().getCurrentUser();
    }

    //screens after login need a session, android may have cleared it
    protected boolean requireLogin() {
        if (SessionManager.getInstance().isLoggedIn()) return true;
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
        return false;
    }

    protected String text(int fieldId) {
        EditText field = findViewById(fieldId);
        return field.getText().toString().trim();
    }

    protected void setText(int viewId, String value) {
        TextView view = findViewById(viewId);
        view.setText(value == null ? "" : value);
    }
}
