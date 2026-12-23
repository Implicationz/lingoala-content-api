package com.lingoala.content.repository;

import com.lingoala.content.domain.ContentHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContentHistoryRepository extends JpaRepository<ContentHistory, Long> {
    Optional<ContentHistory> findByAccountIdAndName(Long accountId, String name);
}
