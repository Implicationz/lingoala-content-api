package com.lingoala.content.service;


import com.lingoala.content.domain.Library;
import com.lingoala.content.domain.LibraryEntry;
import com.lingoala.content.dto.LibraryDto;
import com.lingoala.content.dto.LibraryEntryDto;
import com.lingoala.content.exception.ForbiddenException;
import com.lingoala.content.exception.ResourceNotFoundException;
import com.lingoala.content.mapper.LibraryMapper;
import com.lingoala.content.repository.LibraryRepository;
import com.lingoala.content.repository.LibrarySpecifications;
import com.lingoala.content.utility.EntitySyncUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class LibraryServiceImpl implements LibraryService {

    private final LibraryRepository libraryRepository;
    private final AccountService accountService;
    private final LibraryMapper libraryMapper;

    @Override
    public Optional<LibraryDto> findUnique(LibraryDto libraryDto) {
        return libraryRepository
                .findByAccountIdAndLanguage(accountService.readCurrent().getId(), libraryDto.getLanguage())
                .map(libraryMapper::toDto);
    }

    @Override
    public LibraryDto create(LibraryDto libraryDto) {
        var library = libraryMapper.toEntity(libraryDto);
        library.setAccount(accountService.readCurrent());
        var savedLibrary = libraryRepository.save(library);
        log.info("Library created with id: {}", savedLibrary.getId());
        return libraryMapper.toDto(savedLibrary);
    }

    @Override
    @Transactional(readOnly = true)
    public LibraryDto readById(Long id) {
        var library = requireOwned(id);
        log.info("Library found with id: {}", id);
        return libraryMapper.toDto(library);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LibraryDto> readAll() {
        log.info("Reading all librarys");
        return libraryRepository.findAll(LibrarySpecifications.isOwnedBy(accountService.readCurrent())).stream()
                .map(libraryMapper::toDto)
                .toList();
    }

    @Override
    public LibraryDto update(Long id, LibraryDto libraryDto) {
        var existingLibrary = requireOwned(id);
        libraryMapper.updateEntityFromDto(libraryDto, existingLibrary);
        EntitySyncUtils.syncChildEntities(existingLibrary.getEntries(), libraryDto.getEntries(),
                LibraryEntry::getId,
                LibraryEntryDto::getId,
                libraryMapper::toEntity,
                entry -> entry.setLibrary(existingLibrary),
                libraryMapper::updateEntityFromDto
                );
        libraryRepository.flush();
        log.info("Library updated with id: {}", id);
        return libraryMapper.toDto(existingLibrary);
    }

    @Override
    public void delete(Long id) {
        libraryRepository.delete(requireOwned(id));
        log.info("Library deleted with id: {}", id);
    }

    private Library requireOwned(Long id) {
        var account = accountService.readCurrent();
        var library = libraryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Library not found"));
        if (!library.isOwnedBy(account)) {
            throw new ForbiddenException("Library not owned by current account: " + id);
        }
        return library;
    }
}