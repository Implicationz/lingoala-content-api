package com.lingoala.content.service;

import com.lingoala.content.domain.LibraryContent;
import com.lingoala.content.domain.LibraryContentPart;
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

    LibraryContent importContent(LibraryContent input) {
        var parts = input.getParts();
        LibraryContent content;
        if (input.getId() == null) {
            content = input;
            content.setParts(new ArrayList<>());
            content = libraryContentRepository.save(content);
        } else {
            content = libraryContentRepository.findById(input.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("LibraryContent not found"));
        }
        appendParts(content, parts);
        return content;
    }

    void appendParts(LibraryContent parent, List<LibraryContentPart> parts) {
        if (parts == null) {
            return;
        }
        if (parent.getParts() == null) {
            parent.setParts(new ArrayList<>());
        }
        for (var part : parts) {
            var child = importContent(part.getChild());
            part.setId(null);
            part.setParent(parent);
            part.setChild(child);
            // Assign an ID before adding: transient parts compare equal by their null IDs.
            parent.getParts().add(libraryContentPartRepository.save(part));
        }
    }
}
