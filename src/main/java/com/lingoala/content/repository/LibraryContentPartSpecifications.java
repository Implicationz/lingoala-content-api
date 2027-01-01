package com.lingoala.content.repository;

import com.lingoala.content.domain.Account;
import com.lingoala.content.domain.LibraryContentPart;
import org.springframework.data.jpa.domain.Specification;

public class LibraryContentPartSpecifications {

    public static Specification<LibraryContentPart> isParentViewableBy(Account viewer) {
        return (root, query, cb) -> LibraryContentSpecifications.viewablePredicate(root.get("parent"), viewer, cb);
    }
}
