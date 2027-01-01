package com.lingoala.content.repository;

import com.lingoala.content.domain.ContentHistoryEntry;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ContentHistoryEntryRepository extends JpaRepository<ContentHistoryEntry, Long>, JpaSpecificationExecutor<ContentHistoryEntry> {

    List<ContentHistoryEntry> findByHistoryIdOrderByCreatedAtDesc(Long historyId, Pageable pageable);
}
