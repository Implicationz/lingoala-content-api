package com.lingoala.content.service;


import com.lingoala.content.domain.Account;
import com.lingoala.content.domain.LibraryContentPart;
import com.lingoala.content.dto.LibraryContentPartDto;
import com.lingoala.content.exception.ForbiddenException;
import com.lingoala.content.exception.ResourceNotFoundException;
import com.lingoala.content.mapper.LibraryContentPartMapper;
import com.lingoala.content.repository.LibraryContentPartRepository;
import com.lingoala.content.repository.LibraryContentPartSpecifications;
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
public class LibraryContentPartServiceImpl implements LibraryContentPartService {

    private final LibraryContentPartRepository libraryContentPartRepository;
    private final LibraryContentRepository libraryContentRepository;
    private final LibraryContentPartMapper libraryContentPartMapper;
    private final AccountService accountService;

    @Override
    public LibraryContentPartDto create(LibraryContentPartDto libraryContentPartDto) {
        var account = accountService.readCurrent();
        var libraryContentPart = libraryContentPartMapper.toEntity(libraryContentPartDto);
        var parent = libraryContentRepository.findById(libraryContentPartDto.getParent().getId())
                .orElseThrow(() -> new ResourceNotFoundException("LibraryContent not found"));
        if (!parent.isOwnedBy(account)) {
            throw new ForbiddenException("LibraryContent not owned by current account: " + parent.getId());
        }
        var child = libraryContentRepository.findById(libraryContentPartDto.getChild().getId())
                .orElseThrow(() -> new ResourceNotFoundException("LibraryContent not found"));
        if (!child.isViewableBy(account)) {
            throw new ForbiddenException("LibraryContent not accessible: " + child.getId());
        }
        libraryContentPart.setParent(parent);
        libraryContentPart.setChild(child);
        var savedLibraryContentPart = libraryContentPartRepository.save(libraryContentPart);
        log.info("LibraryContentPart created with id: {}", savedLibraryContentPart.getId());
        return libraryContentPartMapper.toDto(savedLibraryContentPart);
    }

    @Override
    @Transactional(readOnly = true)
    public LibraryContentPartDto readById(Long id) {
        var libraryContentPart = requireViewable(id, accountService.readCurrent());
        log.info("LibraryContentPart found with id: {}", id);
        return libraryContentPartMapper.toDto(libraryContentPart);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LibraryContentPartDto> readAll() {
        log.info("Reading all libraryContentParts");
        var account = accountService.readCurrent();
        return libraryContentPartRepository.findAll(LibraryContentPartSpecifications.isParentViewableBy(account)).stream()
                .map(libraryContentPartMapper::toDto)
                .toList();
    }

    @Override
    public LibraryContentPartDto update(Long id, LibraryContentPartDto libraryContentPartDto) {
        var account = accountService.readCurrent();
        var existingLibraryContentPart = requireOwned(id, account);
        libraryContentPartMapper.updateEntityFromDto(libraryContentPartDto, existingLibraryContentPart);
        var parent = libraryContentRepository.findById(libraryContentPartDto.getParent().getId())
                .orElseThrow(() -> new ResourceNotFoundException("LibraryContent not found"));
        if (!parent.isOwnedBy(account)) {
            throw new ForbiddenException("LibraryContent not owned by current account: " + parent.getId());
        }
        existingLibraryContentPart.setParent(parent);
        var child = libraryContentRepository.findById(libraryContentPartDto.getChild().getId())
                .orElseThrow(() -> new ResourceNotFoundException("LibraryContent not found"));
        if (!child.isViewableBy(account)) {
            throw new ForbiddenException("LibraryContent not accessible: " + child.getId());
        }
        existingLibraryContentPart.setChild(child);
        log.info("LibraryContentPart updated with id: {}", id);
        return libraryContentPartMapper.toDto(existingLibraryContentPart);
    }

    @Override
    public void delete(Long id) {
        var existingLibraryContentPart = requireOwned(id, accountService.readCurrent());
        libraryContentPartRepository.delete(existingLibraryContentPart);
        log.info("LibraryContentPart deleted with id: {}", id);
    }

    private LibraryContentPart requireViewable(Long id, Account account) {
        var libraryContentPart = findOrThrow(id);
        if (!libraryContentPart.getParent().isViewableBy(account)) {
            throw new ForbiddenException("LibraryContentPart not accessible: " + id);
        }
        return libraryContentPart;
    }

    private LibraryContentPart requireOwned(Long id, Account account) {
        var libraryContentPart = findOrThrow(id);
        if (!libraryContentPart.isOwnedBy(account)) {
            throw new ForbiddenException("LibraryContentPart not owned by current account: " + id);
        }
        return libraryContentPart;
    }

    private LibraryContentPart findOrThrow(Long id) {
        return libraryContentPartRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LibraryContentPart not found"));
    }
}