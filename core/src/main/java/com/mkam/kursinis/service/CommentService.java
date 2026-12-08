package com.mkam.kursinis.service;

import com.mkam.kursinis.db.AccessDeniedException;
import com.mkam.kursinis.db.Transactions;
import com.mkam.kursinis.model.Comment;
import com.mkam.kursinis.model.Company;
import com.mkam.kursinis.model.User;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//public questions and answers on a provider profile
public class CommentService {

    //one comment with all its answers
    public record CommentNode(Comment comment, List<CommentNode> replies) {
    }

    public List<CommentNode> tree(Long companyId) {
        List<Comment> comments = Transactions.read(em -> em.createQuery(
                        "select c from Comment c where c.company.id = :id order by c.dateCreated", Comment.class)
                .setParameter("id", companyId)
                .getResultList());
        //group by parent once, so the tree is built without extra queries
        Map<Long, List<Comment>> children = new HashMap<>();
        List<Comment> roots = new ArrayList<>();
        for (Comment comment : comments) {
            if (comment.getParent() == null) {
                roots.add(comment);
            } else {
                children.computeIfAbsent(comment.getParent().getId(), key -> new ArrayList<>()).add(comment);
            }
        }
        List<CommentNode> result = new ArrayList<>();
        for (Comment root : roots) result.add(buildNode(root, children));
        return result;
    }

    //recursion, depth is not limited
    private CommentNode buildNode(Comment comment, Map<Long, List<Comment>> children) {
        List<CommentNode> replies = new ArrayList<>();
        for (Comment child : children.getOrDefault(comment.getId(), List.of())) {
            replies.add(buildNode(child, children));
        }
        return new CommentNode(comment, replies);
    }

    public Comment add(User user, Long companyId, Long parentId, String text) {
        return Transactions.call(em -> {
            User author = Transactions.required(em, User.class, user.getId(), "Autorius");
            AccessRules.requireNotBlocked(author);
            Comment comment = new Comment();
            comment.setCompany(Transactions.required(em, Company.class, companyId, "Įmonė"));
            comment.setAuthor(author);
            if (parentId != null) comment.setParent(Transactions.required(em, Comment.class, parentId, "Komentaras"));
            comment.setText(text);
            Validation.validate(comment);
            em.persist(comment);
            return comment;
        });
    }

    //only the author edits
    public Comment edit(User user, Long commentId, String text) {
        return Transactions.call(em -> {
            Comment comment = Transactions.required(em, Comment.class, commentId, "Komentaras");
            if (!comment.getAuthor().getId().equals(user.getId()))
                throw new AccessDeniedException("Redaguoti galima tik savo komentarą.");
            if (comment.isRemoved()) Validation.fail("Pašalinto komentaro redaguoti negalima.");
            comment.setText(text);
            Validation.validate(comment);
            comment.setEdited(true);
            return comment;
        });
    }

    //admin hides it, answers stay in the tree
    public void remove(User user, Long commentId) {
        AccessRules.requireAdmin(user);
        Transactions.run(em -> Transactions.required(em, Comment.class, commentId, "Komentaras").setRemoved(true));
    }
}
