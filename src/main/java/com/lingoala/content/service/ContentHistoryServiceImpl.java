package com.lingoala.content.service;

import com.lingoala.content.domain.ContentHistory;
import com.lingoala.content.dto.ContentHistoryDto;
import com.lingoala.content.exception.ForbiddenException;
import com.lingoala.content.exception.ResourceNotFoundException;
import com.lingoala.content.mapper.ContentHistoryMapper;
import com.lingoala.content.repository.ContentHistoryEntryRepository;
import com.lingoala.content.repository.ContentHistoryRepository;
import com.lingoala.content.repository.ContentHistorySpecifications;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ContentHistoryServiceImpl implements ContentHistoryService {

    private static final int RECENT_ENTRY_LIMIT = 20;

    private final ContentHistoryRepository contentHistoryRepository;
    private final ContentHistoryEntryRepository contentHistoryEntryRepository;
    private final AccountService accountService;
    private final ContentHistoryMapper contentHistoryMapper;

    @Override
    public Optional<ContentHistoryDto> findUnique(ContentHistoryDto contentHistoryDto) {
        return contentHistoryRepository
                .findByAccountIdAndName(accountService.readCurrent().getId(), contentHistoryDto.getName())
                .map(this::toDto);
    }

    @Override
    public ContentHistoryDto create(ContentHistoryDto contentHistoryDto) {
        var contentHistory = contentHistoryMapper.toEntity(contentHistoryDto);
        contentHistory.setAccount(accountService.readCurrent());

        var savedContentHistory = contentHistoryRepository.save(contentHistory);
        log.info("ContentHistory created with id: {}", savedContentHistory.getId());
        return toDto(savedContentHistory);
    }

    @Override
    @Transactional(readOnly = true)
    public ContentHistoryDto readById(Long id) {
        var contentHistory = requireOwned(id);
        log.info("ContentHistory found with id: {}", id);
        return toDto(contentHistory);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContentHistoryDto> readAll() {
        log.info("Reading all contentHistories");
        return contentHistoryRepository.findAll(ContentHistorySpecifications.isOwnedBy(accountService.readCurrent())).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public ContentHistoryDto update(Long id, ContentHistoryDto contentHistoryDto) {
        var existingContentHistory = requireOwned(id);
        contentHistoryMapper.updateEntityFromDto(contentHistoryDto, existingContentHistory);
        contentHistoryRepository.flush();
        log.info("ContentHistory updated with id: {}", id);
        return toDto(existingContentHistory);
    }

    @Override
    public void delete(Long id) {
        contentHistoryRepository.delete(requireOwned(id));
        log.info("ContentHistory deleted with id: {}", id);
    }

    private ContentHistory requireOwned(Long id) {
        var account = accountService.readCurrent();
        var contentHistory = contentHistoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ContentHistory not found"));
        if (!contentHistory.isOwnedBy(account)) {
            throw new ForbiddenException("ContentHistory not owned by current account: " + id);
        }
        return contentHistory;
    }

    private ContentHistoryDto toDto(ContentHistory contentHistory) {
        var contentHistoryDto = contentHistoryMapper.toDto(contentHistory);
        var recentEntries = contentHistoryEntryRepository
                .findByHistoryIdOrderByCreatedAtDesc(contentHistory.getId(), PageRequest.of(0, RECENT_ENTRY_LIMIT));
        contentHistoryDto.setEntries(recentEntries.stream()
                .map(contentHistoryMapper::toDto)
                .toList());
        return contentHistoryDto;
    }
}
