package com.lingoala.content.service;


import com.lingoala.content.domain.Account;
import com.lingoala.content.domain.LibraryEntry;
import com.lingoala.content.dto.LibraryEntryDto;
import com.lingoala.content.exception.ForbiddenException;
import com.lingoala.content.exception.ResourceNotFoundException;
import com.lingoala.content.mapper.LibraryEntryMapper;
import com.lingoala.content.repository.LibraryContentRepository;
import com.lingoala.content.repository.LibraryEntryRepository;
import com.lingoala.content.repository.LibraryEntrySpecifications;
import com.lingoala.content.repository.LibraryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class LibraryEntryServiceImpl implements LibraryEntryService {

    private final LibraryEntryRepository libraryEntryRepository;
    private final LibraryContentRepository libraryContentRepository;
    private final LibraryRepository libraryRepository;
    private final LibraryEntryMapper libraryEntryMapper;
    private final AccountService accountService;

    @Override
    public LibraryEntryDto create(LibraryEntryDto libraryEntryDto) {
        var account = accountService.readCurrent();
        var libraryEntry = libraryEntryMapper.toEntity(libraryEntryDto);
        var library = libraryRepository.findById(libraryEntryDto.getLibrary().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Library not found"));
        if (!library.isOwnedBy(account)) {
            throw new ForbiddenException("Library not owned by current account: " + library.getId());
        }
        var content = libraryContentRepository.findById(libraryEntryDto.getContent().getId())
                .orElseThrow(() -> new ResourceNotFoundException("LibraryContent not found"));
        if (!content.isViewableBy(account)) {
            throw new ForbiddenException("LibraryContent not accessible: " + content.getId());
        }
        libraryEntry.setLibrary(library);
        libraryEntry.setContent(content);
        var savedLibraryEntry = libraryEntryRepository.save(libraryEntry);
        log.info("LibraryEntry created with id: {}", savedLibraryEntry.getId());
        return libraryEntryMapper.toDto(savedLibraryEntry);
    }

    @Override
    @Transactional(readOnly = true)
    public LibraryEntryDto readById(Long id) {
        var libraryEntry = requireOwned(id, accountService.readCurrent());
        log.info("LibraryEntry found with id: {}", id);
        return libraryEntryMapper.toDto(libraryEntry);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LibraryEntryDto> readAll() {
        log.info("Reading all libraryEntrys");
        var account = accountService.readCurrent();
        return libraryEntryRepository.findAll(LibraryEntrySpecifications.isOwnedBy(account)).stream()
                .map(libraryEntryMapper::toDto)
                .toList();
    }

    @Override
    public LibraryEntryDto update(Long id, LibraryEntryDto libraryEntryDto) {
        var account = accountService.readCurrent();
        var existingLibraryEntry = requireOwned(id, account);
        libraryEntryMapper.updateEntityFromDto(libraryEntryDto, existingLibraryEntry);
        var content = libraryContentRepository.findById(libraryEntryDto.getContent().getId())
                .orElseThrow(() -> new ResourceNotFoundException("LibraryContent not found"));
        if (!content.isViewableBy(account)) {
            throw new ForbiddenException("LibraryContent not accessible: " + content.getId());
        }
        existingLibraryEntry.setContent(content);
        log.info("LibraryEntry updated with id: {}", id);
        return libraryEntryMapper.toDto(existingLibraryEntry);
    }

    @Override
    public void delete(Long id) {
        var existingLibraryEntry = requireOwned(id, accountService.readCurrent());
        libraryEntryRepository.delete(existingLibraryEntry);
        log.info("LibraryEntry deleted with id: {}", id);
    }

    private LibraryEntry requireOwned(Long id, Account account) {
        var libraryEntry = libraryEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LibraryEntry not found"));
        if (!libraryEntry.isOwnedBy(account)) {
            throw new ForbiddenException("LibraryEntry not owned by current account: " + id);
        }
        return libraryEntry;
    }
}