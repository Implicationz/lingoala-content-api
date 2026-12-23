package com.lingoala.content.repository;

import com.lingoala.content.domain.ContentHistoryEntry;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContentHistoryEntryRepository extends JpaRepository<ContentHistoryEntry, Long> {

    List<ContentHistoryEntry> findByHistoryIdOrderByCreatedAtDesc(Long historyId, Pageable pageable);
}
