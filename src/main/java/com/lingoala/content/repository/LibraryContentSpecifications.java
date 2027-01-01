package com.lingoala.content.repository;

import com.lingoala.content.domain.*;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.Collection;
import java.util.concurrent.ThreadLocalRandom;


public class LibraryContentSpecifications {

    public static Specification<LibraryContent> hasLanguage(LanguageCode language) {
        return (root, query, cb) -> language == null ? null : cb.equal(root.get("language"), language);
    }

    public static Specification<LibraryContent> hasSubject(Subject subject) {
        return (root, query, cb) -> subject == null ? null : cb.equal(root.get("subject"), subject);
    }

    public static Specification<LibraryContent> hasTopic(Topic topic) {
        return (root, query, cb) -> topic == null ? null : cb.equal(root.get("topic"), topic);
    }

    public static Specification<LibraryContent> hasType(ContentType type) {
        return (root, query, cb) -> type == null ? null : cb.equal(root.get("type"), type);
    }

    public static Specification<LibraryContent> randomOrder() {
        final var seed = ThreadLocalRandom.current().nextDouble();
        return (root, query, cb) -> {
            query.orderBy(
                    cb.asc(cb.abs(cb.diff(root.get("randomSeed"), seed)))
            );
            return cb.conjunction();
        };
    }

    public static Specification<LibraryContent> createdOrder() {
        return (root, query, cb) -> {
            query.orderBy(cb.desc(root.get("createdAt")));
            return cb.conjunction();
        };
    }

    public static Specification<LibraryContent> hasIdIn(Collection<Long> ids) {
        return (root, query, cb) -> root.get("id").in(ids);
    }

    public static Specification<LibraryContent> isOwnedBy(Account account) {
        return (root, query, cb) -> ownedPredicate(root, account, cb);
    }

    public static Specification<LibraryContent> isViewableBy(Account viewer) {
        return (root, query, cb) -> viewablePredicate(root, viewer, cb);
    }

    public static Predicate ownedPredicate(Path<?> content, Account account, CriteriaBuilder cb) {
        if (account == null || account.getId() == null) {
            return cb.disjunction();
        }
        return cb.equal(content.get("owner").get("id"), account.getId());
    }

    public static Predicate viewablePredicate(Path<?> content, Account viewer, CriteriaBuilder cb) {
        if (viewer == null || viewer.getId() == null) {
            return cb.disjunction();
        }
        var levels = AccessLevel.visibleTo(viewer.getSubscriptionType());
        return cb.or(
                ownedPredicate(content, viewer, cb),
                content.get("accessLevel").in(levels)
        );
    }
}
