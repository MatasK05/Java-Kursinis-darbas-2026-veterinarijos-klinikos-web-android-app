package com.mkam.kursinis.api.dto;

import com.mkam.kursinis.model.Message;
import java.time.LocalDateTime;

public record MessageResponse(Long id, Long senderId, String senderName, String recipientName, String text,
                              LocalDateTime sentAt, LocalDateTime readAt, boolean edited, boolean unread, boolean mine) {
    public static MessageResponse from(Message message, Long userId, boolean unread) {
        String recipient = message.getRecipient() == null ? null : message.getRecipient().getFullName();
        return new MessageResponse(message.getId(), message.getSender().getId(), message.getSender().getFullName(),
                recipient, message.getText(), message.getSentAt(), message.getReadAt(), message.isEdited(), unread,
                message.getSender().getId().equals(userId));
    }
}
