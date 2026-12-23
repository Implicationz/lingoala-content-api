package com.lingoala.content.service;

import com.lingoala.content.dto.ContentHistoryEntryDto;
import com.lingoala.content.exception.ResourceNotFoundException;
import com.lingoala.content.mapper.ContentHistoryEntryMapper;
import com.lingoala.content.repository.ContentHistoryEntryRepository;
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

    @Override
    public ContentHistoryEntryDto create(ContentHistoryEntryDto contentHistoryEntryDto) {
        var contentHistoryEntry = contentHistoryEntryMapper.toEntity(contentHistoryEntryDto);
        contentHistoryEntry.setContent(libraryContentRepository.getReferenceById(contentHistoryEntryDto.getContent().getId()));
        contentHistoryEntry.setHistory(contentHistoryRepository.getReferenceById(contentHistoryEntryDto.getHistory().getId()));
        var savedContentHistoryEntry = contentHistoryEntryRepository.save(contentHistoryEntry);
        log.info("ContentHistoryEntry created with id: {}", savedContentHistoryEntry.getId());
        return contentHistoryEntryMapper.toDto(savedContentHistoryEntry);
    }

    @Override
    @Transactional(readOnly = true)
    public ContentHistoryEntryDto readById(Long id) {
        var contentHistoryEntry = contentHistoryEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ContentHistoryEntry not found"));
        log.info("ContentHistoryEntry found with id: {}", id);
        return contentHistoryEntryMapper.toDto(contentHistoryEntry);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContentHistoryEntryDto> readAll() {
        log.info("Reading all contentHistoryEntries");
        return contentHistoryEntryRepository.findAll().stream()
                .map(contentHistoryEntryMapper::toDto)
                .toList();
    }

    @Override
    public ContentHistoryEntryDto update(Long id, ContentHistoryEntryDto contentHistoryEntryDto) {
        var existingContentHistoryEntry = contentHistoryEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ContentHistoryEntry not found"));
        contentHistoryEntryMapper.updateEntityFromDto(contentHistoryEntryDto, existingContentHistoryEntry);
        existingContentHistoryEntry.setContent(libraryContentRepository.getReferenceById(contentHistoryEntryDto.getContent().getId()));
        contentHistoryEntryRepository.flush();
        log.info("ContentHistoryEntry updated with id: {}", id);
        return contentHistoryEntryMapper.toDto(existingContentHistoryEntry);
    }

    @Override
    public void delete(Long id) {
        contentHistoryEntryRepository.deleteById(id);
        log.info("ContentHistoryEntry deleted with id: {}", id);
    }
}
