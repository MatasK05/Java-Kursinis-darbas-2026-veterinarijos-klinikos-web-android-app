package com.mkam.kursinis;

import static com.mkam.kursinis.Utils.MESSAGES_URL;
import static com.mkam.kursinis.Utils.RESERVATIONS_URL;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.mkam.kursinis.model.Message;

import java.util.List;

//messages of one reservation, own on the right, unread ones are yellow
public class ChatActivity extends BaseActivity {
    private long reservationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        reservationId = getIntent().getLongExtra("reservationId", 0);
        setScreen(R.layout.activity_chat, "Pokalbis", "Rezervacija #" + reservationId + " · ilgai paspauskite savo žinutę, kad ją pataisytumėte");
        if (requireLogin()) load();
    }

    //opening the chat marks messages as read on the server
    private void load() {
        Utils.request(this, RESERVATIONS_URL + "/" + reservationId + "/messages", null, "GET", response -> {
            List<Message> messages = Utils.GSON.fromJson(response, new TypeToken<List<Message>>() {}.getType());
            show(messages);
        });
    }

    private void show(List<Message> messages) {
        LinearLayout list = findViewById(R.id.list);
        list.removeAllViews();
        if (messages.isEmpty()) Cards.empty(list, "Žinučių dar nėra. Parašykite pirmą.");
        for (Message message : messages) list.addView(bubble(list, message));
        ScrollView scroll = findViewById(R.id.scroll);
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    private View bubble(LinearLayout list, Message message) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_bubble, list, false);
        String to = message.recipientName == null ? "visiems" : message.recipientName;
        String edited = message.edited ? " · redaguota" : "";
        ((TextView) view.findViewById(R.id.bubbleMeta)).setText(message.senderName + " → " + to + " · " + Utils.date(message.sentAt) + edited);
        TextView text = view.findViewById(R.id.bubbleText);
        text.setText(message.text);
        String state = message.unread ? "nauja" : message.readAt == null ? "neperskaityta" : "perskaityta " + Utils.date(message.readAt);
        ((TextView) view.findViewById(R.id.bubbleState)).setText(state);
        if (message.unread) {
            view.setBackgroundResource(R.drawable.card_unread);
            text.setTypeface(null, Typeface.BOLD);
        } else {
            view.setBackgroundResource(message.mine ? R.drawable.bubble_mine : R.drawable.bubble_other);
        }
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) view.getLayoutParams();
        params.gravity = message.mine ? Gravity.END : Gravity.START;
        if (message.mine) view.setOnLongClickListener(v -> edit(message));
        return view;
    }

    public void send(View view) {
        String text = text(R.id.messageField);
        if (text.isEmpty()) return;
        JsonObject json = new JsonObject();
        json.addProperty("text", text);
        Utils.request(this, RESERVATIONS_URL + "/" + reservationId + "/messages", Utils.GSON.toJson(json), "POST", response -> {
            setText(R.id.messageField, "");
            load();
        });
    }

    private boolean edit(Message message) {
        EditText field = new EditText(this);
        field.setText(message.text);
        new AlertDialog.Builder(this)
                .setTitle("Pataisyti žinutę")
                .setView(field)
                .setPositiveButton("Išsaugoti", (dialog, which) -> {
                    JsonObject json = new JsonObject();
                    json.addProperty("text", field.getText().toString());
                    Utils.request(this, MESSAGES_URL + message.id, Utils.GSON.toJson(json), "PUT", response -> load());
                })
                .setNegativeButton("Atšaukti", null)
                .show();
        return true;
    }
}
