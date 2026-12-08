package com.mkam.kursinis;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

//adds a white card with title, badge and text to a list container
public final class Cards {
    private Cards() {
    }

    public static View add(LinearLayout container, String title, String badge, String text, boolean highlighted,
                           View.OnClickListener onClick) {
        View card = LayoutInflater.from(container.getContext()).inflate(R.layout.item_card, container, false);
        ((TextView) card.findViewById(R.id.cardTitle)).setText(title);
        TextView badgeView = card.findViewById(R.id.cardBadge);
        badgeView.setText(badge);
        badgeView.setVisibility(badge == null || badge.isEmpty() ? View.GONE : View.VISIBLE);
        TextView textView = card.findViewById(R.id.cardText);
        textView.setText(text);
        textView.setVisibility(text == null || text.isEmpty() ? View.GONE : View.VISIBLE);
        if (highlighted) card.setBackgroundResource(R.drawable.card_unread);
        if (onClick != null) card.setOnClickListener(onClick);
        container.addView(card);
        return card;
    }

    public static void empty(LinearLayout container, String message) {
        TextView view = new TextView(container.getContext());
        view.setText(message);
        view.setTextColor(container.getContext().getColor(R.color.text_soft));
        view.setPadding(4, 16, 4, 16);
        container.addView(view);
    }
}
