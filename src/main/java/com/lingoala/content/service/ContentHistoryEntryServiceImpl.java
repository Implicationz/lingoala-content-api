package com.lingoala.content.service;

import com.lingoala.content.domain.Account;
import com.lingoala.content.domain.ContentHistoryEntry;
import com.lingoala.content.dto.ContentHistoryEntryDto;
import com.lingoala.content.exception.ForbiddenException;
import com.lingoala.content.exception.ResourceNotFoundException;
import com.lingoala.content.mapper.ContentHistoryEntryMapper;
import com.lingoala.content.repository.ContentHistoryEntryRepository;
import com.lingoala.content.repository.ContentHistoryEntrySpecifications;
import com.lingoala.content.repository.ContentHistoryRepository;
import com.lingoala.content.repository.LibraryContentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ContentHistoryEntryServiceImpl implements ContentHistoryEntryService {

    private final ContentHistoryEntryRepository contentHistoryEntryRepository;
    private final LibraryContentRepository libraryContentRepository;
    private final ContentHistoryRepository contentHistoryRepository;
    private final ContentHistoryEntryMapper contentHistoryEntryMapper;
    private final AccountService accountService;

    @Override
    public ContentHistoryEntryDto create(ContentHistoryEntryDto contentHistoryEntryDto) {
        var account = accountService.readCurrent();
        var contentHistoryEntry = contentHistoryEntryMapper.toEntity(contentHistoryEntryDto);
        var history = contentHistoryRepository.findById(contentHistoryEntryDto.getHistory().getId())
                .orElseThrow(() -> new ResourceNotFoundException("ContentHistory not found"));
        if (!history.isOwnedBy(account)) {
            throw new ForbiddenException("ContentHistory not owned by current account: " + history.getId());
        }
        var content = libraryContentRepository.findById(contentHistoryEntryDto.getContent().getId())
                .orElseThrow(() -> new ResourceNotFoundException("LibraryContent not found"));
        if (!content.isViewableBy(account)) {
            throw new ForbiddenException("LibraryContent not accessible: " + content.getId());
        }
        contentHistoryEntry.setHistory(history);
        contentHistoryEntry.setContent(content);
        var savedContentHistoryEntry = contentHistoryEntryRepository.save(contentHistoryEntry);
        log.info("ContentHistoryEntry created with id: {}", savedContentHistoryEntry.getId());
        return contentHistoryEntryMapper.toDto(savedContentHistoryEntry);
    }

    @Override
    @Transactional(readOnly = true)
    public ContentHistoryEntryDto readById(Long id) {
        var contentHistoryEntry = requireOwned(id, accountService.readCurrent());
        log.info("ContentHistoryEntry found with id: {}", id);
        return contentHistoryEntryMapper.toDto(contentHistoryEntry);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContentHistoryEntryDto> readAll() {
        log.info("Reading all contentHistoryEntries");
        var account = accountService.readCurrent();
        return contentHistoryEntryRepository.findAll(ContentHistoryEntrySpecifications.isOwnedBy(account)).stream()
                .map(contentHistoryEntryMapper::toDto)
                .toList();
    }

    @Override
    public ContentHistoryEntryDto update(Long id, ContentHistoryEntryDto contentHistoryEntryDto) {
        var account = accountService.readCurrent();
        var existingContentHistoryEntry = requireOwned(id, account);
        contentHistoryEntryMapper.updateEntityFromDto(contentHistoryEntryDto, existingContentHistoryEntry);
        var content = libraryContentRepository.findById(contentHistoryEntryDto.getContent().getId())
                .orElseThrow(() -> new ResourceNotFoundException("LibraryContent not found"));
        if (!content.isViewableBy(account)) {
            throw new ForbiddenException("LibraryContent not accessible: " + content.getId());
        }
        existingContentHistoryEntry.setContent(content);
        contentHistoryEntryRepository.flush();
        log.info("ContentHistoryEntry updated with id: {}", id);
        return contentHistoryEntryMapper.toDto(existingContentHistoryEntry);
    }

    @Override
    public void delete(Long id) {
        var existingContentHistoryEntry = requireOwned(id, accountService.readCurrent());
        contentHistoryEntryRepository.delete(existingContentHistoryEntry);
        log.info("ContentHistoryEntry deleted with id: {}", id);
    }

    private ContentHistoryEntry requireOwned(Long id, Account account) {
        var contentHistoryEntry = contentHistoryEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ContentHistoryEntry not found"));
        if (!contentHistoryEntry.isOwnedBy(account)) {
            throw new ForbiddenException("ContentHistoryEntry not owned by current account: " + id);
        }
        return contentHistoryEntry;
    }
}
