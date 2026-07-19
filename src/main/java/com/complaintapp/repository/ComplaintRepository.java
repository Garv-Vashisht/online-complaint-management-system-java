package com.complaintapp.repository;

import com.complaintapp.model.Complaint;
import com.complaintapp.model.ComplaintCategory;
import com.complaintapp.model.ComplaintPriority;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ComplaintRepository {

    private final Map<Long, Complaint> complaints = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(1000);

    public Complaint save(long userId, String title, String description,
                           ComplaintCategory category, ComplaintPriority priority) {
        long id = idSeq.incrementAndGet();
        Complaint complaint = new Complaint(id, userId, title, description, category, priority);
        complaints.put(id, complaint);
        return complaint;
    }

    public Optional<Complaint> findById(long id) {
        return Optional.ofNullable(complaints.get(id));
    }

    public List<Complaint> findByUserId(long userId) {
        return complaints.values().stream()
                .filter(c -> c.getUserId() == userId)
                .sorted(Comparator.comparing(Complaint::getCreatedAt))
                .toList();
    }

    public List<Complaint> findAll() {
        return complaints.values().stream()
                .sorted(Comparator.comparing(Complaint::getCreatedAt))
                .toList();
    }
}
