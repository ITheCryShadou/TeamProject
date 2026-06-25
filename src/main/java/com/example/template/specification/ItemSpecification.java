package com.example.template.specification;

import com.example.template.dto.ItemFilterRequest;
import com.example.template.entity.Item;
import com.example.template.entity.Rating;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

public final class ItemSpecification {

    private ItemSpecification() {
    }

    public static Specification<Item> filter(ItemFilterRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.categoryId() != null) {
                predicates.add(cb.equal(root.get("category").get("id"), filter.categoryId()));
            }

            if (filter.userId() != null) {
                predicates.add(cb.equal(root.get("user").get("id"), filter.userId()));
            }

            if (filter.status() != null) {
                predicates.add(cb.equal(root.get("status"), filter.status()));
            }

            if (filter.keyword() != null && !filter.keyword().isBlank()) {
                String keyword = "%" + filter.keyword().toLowerCase() + "%";
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("title")), keyword),
                    cb.like(cb.lower(root.get("description")), keyword)
                ));
            }

            if (filter.createdAfter() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), filter.createdAfter()));
            }

            if (filter.createdBefore() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), filter.createdBefore()));
            }

            if (filter.minRating() != null) {
                Subquery<Double> averageRating = query.subquery(Double.class);
                Root<Rating> ratingRoot = averageRating.from(Rating.class);
                averageRating.select(cb.avg(ratingRoot.get("value")));
                averageRating.where(cb.equal(ratingRoot.get("item"), root));
                predicates.add(cb.greaterThanOrEqualTo(averageRating, filter.minRating().doubleValue()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
