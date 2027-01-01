package com.lingoala.content.repository;

import com.lingoala.content.domain.Account;
import com.lingoala.content.domain.ContentHistoryEntry;
import org.springframework.data.jpa.domain.Specification;

public class ContentHistoryEntrySpecifications {

    public static Specification<ContentHistoryEntry> isOwnedBy(Account account) {
        return (root, query, cb) -> account == null || account.getId() == null
                ? cb.disjunction()
                : cb.equal(root.get("history").get("account").get("id"), account.getId());
    }
}
