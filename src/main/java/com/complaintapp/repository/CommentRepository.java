package com.complaintapp.repository;

import com.complaintapp.model.Comment;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class CommentRepository {

    private final Map<Long, List<Comment>> commentsByComplaintId = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(5000);

    public Comment save(long complaintId, long authorId, String text) {
        long id = idSeq.incrementAndGet();
        Comment comment = new Comment(id, complaintId, authorId, text);
        commentsByComplaintId
                .computeIfAbsent(complaintId, k -> new ArrayList<>())
                .add(comment);
        return comment;
    }

    public List<Comment> findByComplaintId(long complaintId) {
        return commentsByComplaintId.getOrDefault(complaintId, List.of()).stream()
                .sorted(Comparator.comparing(Comment::getCreatedAt))
                .toList();
    }
}
