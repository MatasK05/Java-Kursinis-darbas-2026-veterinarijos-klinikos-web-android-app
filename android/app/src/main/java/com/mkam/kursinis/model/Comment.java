package com.mkam.kursinis.model;

import java.util.List;

//replies are comments too, so the tree comes in one answer
public class Comment {
    public Long id;
    public Long authorId;
    public String authorName;
    public String text;
    public String created;
    public boolean edited;
    public boolean removed;
    public List<Comment> replies;
}
