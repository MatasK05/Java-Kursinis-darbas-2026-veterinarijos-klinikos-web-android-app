package com.mkam.kursinis.api.dto;

import com.mkam.kursinis.model.Comment;
import com.mkam.kursinis.service.CommentService.CommentNode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//answers are nested, the same way as in the database
public record CommentResponse(Long id, Long authorId, String authorName, String text, LocalDateTime created,
                              boolean edited, boolean removed, List<CommentResponse> replies) {
    public static CommentResponse from(CommentNode node) {
        List<CommentResponse> replies = new ArrayList<>();
        for (CommentNode reply : node.replies()) replies.add(from(reply));
        Comment comment = node.comment();
        return new CommentResponse(comment.getId(), comment.getAuthor().getId(), comment.getAuthor().getFullName(),
                comment.getVisibleText(), comment.getDateCreated(), comment.isEdited(), comment.isRemoved(), replies);
    }
}
