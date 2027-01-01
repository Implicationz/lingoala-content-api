package com.lingoala.content.service;

import com.lingoala.content.domain.LibraryEntryImport;
import com.lingoala.content.dto.LibraryEntryImportDto;
import com.lingoala.content.exception.ForbiddenException;
import com.lingoala.content.exception.ResourceNotFoundException;
import com.lingoala.content.mapper.LibraryEntryImportMapper;
import com.lingoala.content.repository.LibraryEntryRepository;
import com.lingoala.content.repository.LibraryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class LibraryEntryImportServiceImpl implements LibraryEntryImportService {

    private final LibraryEntryRepository libraryEntryRepository;
    private final LibraryRepository libraryRepository;
    private final LibraryContentImportWriter libraryContentImportWriter;
    private final LibraryEntryImportMapper libraryEntryImportMapper;
    private final AccountService accountService;

    @Override
    public LibraryEntryImportDto create(LibraryEntryImportDto libraryEntryImportDto) {
        var account = accountService.readCurrent();
        var libraryEntryImport = libraryEntryImportMapper.toEntity(libraryEntryImportDto);
        var libraryEntry = libraryEntryImport.getLibraryEntry();
        var inputContent = libraryEntry.getContent();
        var savedLibraryEntry = libraryEntry;
        if (libraryEntry.getId() != null) {
            savedLibraryEntry = libraryEntryRepository.findById(libraryEntry.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("LibraryEntry not found"));
            if (!savedLibraryEntry.isOwnedBy(account)) {
                throw new ForbiddenException("LibraryEntry not owned by current account: " + savedLibraryEntry.getId());
            }
            libraryContentImportWriter.appendParts(savedLibraryEntry.getContent(), inputContent.getParts(), account);
        } else {
            var library = libraryRepository.findById(libraryEntry.getLibrary().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Library not found"));
            if (!library.isOwnedBy(account)) {
                throw new ForbiddenException("Library not owned by current account: " + library.getId());
            }
            libraryEntry.setContent(libraryContentImportWriter.importContent(inputContent, account));
            libraryEntry.setLibrary(library);
            savedLibraryEntry = libraryEntryRepository.save(libraryEntry);
        }
        log.info("LibraryEntryImport created with id: {}", savedLibraryEntry.getId());
        var savedLibraryEntryImport = LibraryEntryImport.builder()
                .libraryEntry(savedLibraryEntry)
                .build();
        return libraryEntryImportMapper.toDto(savedLibraryEntryImport);
    }
}