package com.lingoala.content.repository;

import com.lingoala.content.domain.ContentHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ContentHistoryRepository extends JpaRepository<ContentHistory, Long>, JpaSpecificationExecutor<ContentHistory> {
    Optional<ContentHistory> findByAccountIdAndName(Long accountId, String name);
}
