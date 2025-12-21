package com.example.ap.projects.civic_watch.utils;

import com.example.ap.projects.civic_watch.dto.ComplaintFilterDTO;
import com.example.ap.projects.civic_watch.entity.Complaint;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ComplaintSpecifications {

    public static Specification<Complaint> buildSpecification(ComplaintFilterDTO filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Filter by category
            if (filter.getCategory() != null) {
                predicates.add(cb.equal(root.get("category"), filter.getCategory()));
            }

            // Filter by status
            if (filter.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), filter.getStatus()));
            }

            // Filter by date range
            if (filter.getStartDate() != null) {
                LocalDateTime startDateTime = filter.getStartDate().atStartOfDay();
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), startDateTime));
            }
            if (filter.getEndDate() != null) {
                LocalDateTime endDateTime = filter.getEndDate().atTime(23, 59, 59);
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), endDateTime));
            }

            // Filter by keyword (search in description)
            if (filter.getKeyword() != null && !filter.getKeyword().trim().isEmpty()) {
                String keywordPattern = "%" + filter.getKeyword().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("description")), keywordPattern));
            }



            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Complaint> forUser(int userId) {
        return (root, query, cb) -> {
            return cb.equal(root.get("user").get("userId"), userId);
        };
    }
}

