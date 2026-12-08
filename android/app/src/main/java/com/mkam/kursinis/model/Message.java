package com.mkam.kursinis.model;

public class Message {
    public Long id;
    public Long senderId;
    public String senderName;
    public String recipientName;
    public String text;
    public String sentAt;
    public String readAt;
    public boolean edited;
    public boolean unread;
    public boolean mine;
}
