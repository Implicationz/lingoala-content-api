package com.lingoala.content.repository;

import com.lingoala.content.domain.LanguageCode;
import com.lingoala.content.domain.Library;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface LibraryRepository extends JpaRepository<Library, Long>, JpaSpecificationExecutor<Library> {
    Optional<Library> findByLanguage(LanguageCode language);
    Optional<Library> findByAccountIdAndLanguage(Long accountId, LanguageCode language);
}
