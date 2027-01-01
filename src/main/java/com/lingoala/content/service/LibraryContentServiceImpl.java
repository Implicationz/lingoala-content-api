package com.lingoala.content.service;


import com.lingoala.content.domain.Account;
import com.lingoala.content.domain.LibraryContent;
import com.lingoala.content.domain.LibraryContentPart;
import com.lingoala.content.dto.LibraryContentDto;
import com.lingoala.content.dto.LibraryContentPartDto;
import com.lingoala.content.exception.ForbiddenException;
import com.lingoala.content.exception.ResourceNotFoundException;
import com.lingoala.content.mapper.LibraryContentMapper;
import com.lingoala.content.repository.LibraryContentRepository;
import com.lingoala.content.repository.LibraryContentSpecifications;
import com.lingoala.content.utility.EntitySyncUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class LibraryContentServiceImpl implements LibraryContentService {

    private final LibraryContentRepository libraryContentRepository;
    private final LibraryContentMapper libraryContentMapper;
    private final AccountService accountService;

    @Override
    public LibraryContentDto create(LibraryContentDto libraryContentDto) {
        var account = accountService.readCurrent();
        var libraryContent = libraryContentMapper.toEntity(libraryContentDto);
        libraryContent.setOwner(account);
        if (libraryContent.getParts() != null) {
            for (var part : libraryContent.getParts()) {
                part.setChild(requireViewableChild(part.getChild().getId(), account));
            }
        }
        var savedLibraryContent = libraryContentRepository.save(libraryContent);
        log.info("LibraryContent created with id: {}", savedLibraryContent.getId());
        return libraryContentMapper.toDto(savedLibraryContent);
    }

    @Override
    @Transactional(readOnly = true)
    public LibraryContentDto readById(Long id) {
        var libraryContent = requireViewable(id, accountService.readCurrent());
        log.info("LibraryContent found with id: {}", id);
        return libraryContentMapper.toDto(libraryContent);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LibraryContentDto> readAll() {
        log.info("Reading all libraryContents");
        var account = accountService.readCurrent();
        return libraryContentMapper.toDto(libraryContentRepository.findAll(LibraryContentSpecifications.isViewableBy(account)));
    }

    @Override
    public LibraryContentDto update(Long id, LibraryContentDto libraryContentDto) {
        var account = accountService.readCurrent();
        var existingLibraryContent = requireOwned(id, account);
        libraryContentMapper.updateEntityFromDto(libraryContentDto, existingLibraryContent);
        EntitySyncUtils.syncChildEntities(existingLibraryContent.getParts(), libraryContentDto.getParts(),
                LibraryContentPart::getId,
                LibraryContentPartDto::getId,
                libraryContentMapper::toEntity,
                (part) -> {
                    part.setParent(existingLibraryContent);
                },
                (partDto, part) -> {
                    part.setParent(existingLibraryContent);
                    var child = requireViewableChild(partDto.getChild().getId(), account);
                    part.setChild(child);
                    part.setPosition(partDto.getPosition());
                }
        );
        log.info("LibraryContent updated with id: {}", id);
        return libraryContentMapper.toDto(existingLibraryContent);
    }

    @Override
    public void delete(Long id) {
        var existingLibraryContent = requireOwned(id, accountService.readCurrent());
        libraryContentRepository.delete(existingLibraryContent);
        log.info("LibraryContent deleted with id: {}", id);
    }

    private LibraryContent requireViewable(Long id, Account account) {
        var libraryContent = findOrThrow(id);
        if (!libraryContent.isViewableBy(account)) {
            throw new ForbiddenException("LibraryContent not accessible: " + id);
        }
        return libraryContent;
    }

    private LibraryContent requireOwned(Long id, Account account) {
        var libraryContent = findOrThrow(id);
        if (!libraryContent.isOwnedBy(account)) {
            throw new ForbiddenException("LibraryContent not owned by current account: " + id);
        }
        return libraryContent;
    }

    private LibraryContent requireViewableChild(Long id, Account account) {
        return requireViewable(id, account);
    }

    private LibraryContent findOrThrow(Long id) {
        return libraryContentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LibraryContent not found"));
    }
}