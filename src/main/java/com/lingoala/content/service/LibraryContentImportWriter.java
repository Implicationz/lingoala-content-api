package com.lingoala.content.service;

import com.lingoala.content.domain.Account;
import com.lingoala.content.domain.LibraryContent;
import com.lingoala.content.domain.LibraryContentPart;
import com.lingoala.content.exception.ForbiddenException;
import com.lingoala.content.exception.ResourceNotFoundException;
import com.lingoala.content.repository.LibraryContentPartRepository;
import com.lingoala.content.repository.LibraryContentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
class LibraryContentImportWriter {

    private final LibraryContentRepository libraryContentRepository;
    private final LibraryContentPartRepository libraryContentPartRepository;

    LibraryContent importContent(LibraryContent input, Account account) {
        var parts = input.getParts();
        LibraryContent content;
        if (input.getId() == null) {
            content = input;
            content.setOwner(account);
            content.setParts(new ArrayList<>());
            content = libraryContentRepository.save(content);
        } else {
            content = libraryContentRepository.findById(input.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("LibraryContent not found"));
            if (!content.isViewableBy(account)) {
                throw new ForbiddenException("LibraryContent not accessible: " + content.getId());
            }
        }
        appendParts(content, parts, account);
        return content;
    }

    void appendParts(LibraryContent parent, List<LibraryContentPart> parts, Account account) {
        if (parts == null || parts.isEmpty()) {
            return;
        }
        if (!parent.isOwnedBy(account)) {
            throw new ForbiddenException("LibraryContent not owned by current account: " + parent.getId());
        }
        if (parent.getParts() == null) {
            parent.setParts(new ArrayList<>());
        }
        for (var part : parts) {
            var child = importContent(part.getChild(), account);
            part.setId(null);
            part.setParent(parent);
            part.setChild(child);
            // Assign an ID before adding: transient parts compare equal by their null IDs.
            parent.getParts().add(libraryContentPartRepository.save(part));
        }
    }
}