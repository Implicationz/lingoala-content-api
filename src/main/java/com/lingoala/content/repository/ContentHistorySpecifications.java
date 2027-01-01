package com.lingoala.content.repository;

import com.lingoala.content.domain.Account;
import com.lingoala.content.domain.ContentHistory;
import org.springframework.data.jpa.domain.Specification;

public class ContentHistorySpecifications {

    public static Specification<ContentHistory> isOwnedBy(Account account) {
        return (root, query, cb) -> account == null || account.getId() == null
                ? cb.disjunction()
                : cb.equal(root.get("account").get("id"), account.getId());
    }
}
