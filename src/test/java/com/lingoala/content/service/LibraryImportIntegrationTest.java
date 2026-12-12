package com.lingoala.content.service;

import com.lingoala.content.domain.ContentType;
import com.lingoala.content.domain.LanguageCode;
import com.lingoala.content.domain.Library;
import com.lingoala.content.domain.LibraryContent;
import com.lingoala.content.domain.LibraryContentPart;
import com.lingoala.content.domain.LibraryEntry;
import com.lingoala.content.dto.ContentTypeDto;
import com.lingoala.content.dto.LibraryContentDto;
import com.lingoala.content.dto.LibraryContentImportDto;
import com.lingoala.content.dto.LibraryContentPartDto;
import com.lingoala.content.dto.LibraryDto;
import com.lingoala.content.dto.LibraryEntryDto;
import com.lingoala.content.dto.LibraryEntryImportDto;
import com.lingoala.content.exception.ResourceNotFoundException;
import com.lingoala.content.mapper.LibraryContentImportMapperImpl;
import com.lingoala.content.mapper.LibraryEntryImportMapperImpl;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest(properties = {"GAMIFICATION_CLIENT_URL=localhost", "GAMIFICATION_API_KEY=test"})
@ActiveProfiles("test")
@Import({LibraryContentImportWriter.class, LibraryContentImportServiceImpl.class,
        LibraryEntryImportServiceImpl.class, LibraryContentImportMapperImpl.class,
        LibraryEntryImportMapperImpl.class})
class LibraryImportIntegrationTest {

    @Autowired EntityManager entityManager;
    @Autowired LibraryContentImportService contentImportService;
    @Autowired LibraryEntryImportService entryImportService;
    @MockitoBean AccountService accountService;

    @Test
    void appendsAllPartsToExistingContent() {
        var type = createType();
        var parent = createContent(type, "original");
        var oldChild = createContent(type, "old child");
        var oldPart = new LibraryContentPart(parent, 99, oldChild);
        entityManager.persist(oldPart);
        entityManager.flush();
        var id = parent.getId();
        entityManager.clear();

        var input = contentInput(type.getId(), 15);
        input.setId(id);
        input.setTitle("not an update");
        var result = contentImportService.create(new LibraryContentImportDto(input));
        entityManager.flush();
        entityManager.clear();

        var reloaded = entityManager.find(LibraryContent.class, id);
        assertThat(reloaded.getTitle()).isEqualTo("original");
        assertThat(reloaded.getParts()).hasSize(16);
        assertThat(reloaded.getParts()).extracting(part -> part.getChild().getTitle())
                .contains("old child", "child 0", "child 14");
        assertThat(reloaded.getParts()).extracting(LibraryContentPart::getPosition)
                .containsExactlyInAnyOrderElementsOf(IntStream.concat(IntStream.range(0, 15), IntStream.of(99))
                        .boxed().toList());
        assertThat(result.getLibraryContent().getParts()).hasSize(16);
    }

    @Test
    void appendsPartsToExistingEntryWithoutChangingEntryOrContent() {
        var type = createType();
        var parent = createContent(type, "original");
        var library = new Library();
        library.setLanguage(LanguageCode.ENGLISH);
        entityManager.persist(library);
        var entry = new LibraryEntry(library, parent);
        entityManager.persist(entry);
        entityManager.flush();
        var id = entry.getId();
        var contentId = parent.getId();
        entityManager.clear();

        var input = contentInput(type.getId(), 15);
        input.setTitle("not an update");
        var entryDto = LibraryEntryDto.builder().id(id).content(input).build();
        var result = entryImportService.create(new LibraryEntryImportDto(entryDto));
        entityManager.flush();
        entityManager.clear();

        var reloaded = entityManager.find(LibraryEntry.class, id);
        assertThat(reloaded.getContent().getId()).isEqualTo(contentId);
        assertThat(reloaded.getContent().getTitle()).isEqualTo("original");
        assertThat(reloaded.getContent().getParts()).hasSize(15);
        assertThat(result.getLibraryEntry().getContent().getParts()).hasSize(15);
    }

    @Test
    void createsNestedContentBeforeItsParts() {
        var type = createType();
        var input = contentInput(type.getId(), 2);
        var nested = input.getParts().getFirst().getChild();
        nested.setParts(contentInput(type.getId(), 2).getParts());

        var result = contentImportService.create(new LibraryContentImportDto(input));
        entityManager.flush();
        var id = result.getLibraryContent().getId();
        entityManager.clear();

        var reloaded = entityManager.find(LibraryContent.class, id);
        assertThat(reloaded.getParts()).hasSize(2);
        assertThat(reloaded.getParts().stream()
                .filter(part -> part.getPosition() == 0).findFirst().orElseThrow()
                .getChild().getParts()).hasSize(2);
    }

    @Test
    void createsEntryWithNewAndExistingChildren() {
        var type = createType();
        var existingChild = createContent(type, "existing");
        var library = new Library();
        library.setLanguage(LanguageCode.ENGLISH);
        entityManager.persist(library);
        entityManager.flush();
        var childId = existingChild.getId();
        var libraryId = library.getId();
        entityManager.clear();

        var content = contentInput(type.getId(), 2);
        content.getParts().getFirst().getChild().setId(childId);
        content.getParts().getFirst().getChild().setTitle("not an update");
        var libraryDto = new LibraryDto();
        libraryDto.setId(libraryId);
        var entry = LibraryEntryDto.builder().library(libraryDto).content(content).build();
        var result = entryImportService.create(new LibraryEntryImportDto(entry));
        entityManager.flush();
        var entryId = result.getLibraryEntry().getId();
        entityManager.clear();

        var reloaded = entityManager.find(LibraryEntry.class, entryId);
        assertThat(reloaded.getLibrary().getId()).isEqualTo(libraryId);
        assertThat(reloaded.getContent().getParts()).hasSize(2);
        assertThat(reloaded.getContent().getParts()).extracting(part -> part.getChild().getTitle())
                .containsExactlyInAnyOrder("existing", "child 1");
    }

    @Test
    void rejectsMissingExistingContentAndEntry() {
        var content = new LibraryContentDto();
        content.setId(-1L);
        assertThatThrownBy(() -> contentImportService.create(new LibraryContentImportDto(content)))
                .isInstanceOf(ResourceNotFoundException.class);

        var entry = LibraryEntryDto.builder().id(-1L).content(content).build();
        assertThatThrownBy(() -> entryImportService.create(new LibraryEntryImportDto(entry)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private ContentType createType() {
        var type = new ContentType();
        type.setName("Article");
        entityManager.persist(type);
        return type;
    }

    private LibraryContent createContent(ContentType type, String title) {
        var content = new LibraryContent();
        content.setTitle(title);
        content.setLanguage(LanguageCode.ENGLISH);
        content.setType(type);
        content.setParts(new ArrayList<>());
        entityManager.persist(content);
        return content;
    }

    private LibraryContentDto contentInput(Long typeId, int count) {
        var input = new LibraryContentDto();
        input.setTitle("input");
        input.setLanguage(LanguageCode.ENGLISH);
        var type = new ContentTypeDto();
        type.setId(typeId);
        input.setType(type);
        input.setParts(IntStream.range(0, count).mapToObj(index -> {
            var child = new LibraryContentDto();
            child.setTitle("child " + index);
            child.setLanguage(LanguageCode.ENGLISH);
            child.setType(type);
            return LibraryContentPartDto.builder().position(index).child(child).build();
        }).collect(Collectors.toCollection(ArrayList::new)));
        return input;
    }
}
