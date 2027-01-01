package com.lingoala.content.service;

import com.lingoala.content.client.GamificationClient;
import com.lingoala.content.domain.LanguageCode;
import com.lingoala.content.domain.LibraryCarousel;
import com.lingoala.content.domain.LibraryCarouselSlide;
import com.lingoala.content.domain.LibraryEntry;
import com.lingoala.content.dto.LibraryCarouselDto;
import com.lingoala.content.exception.ForbiddenException;
import com.lingoala.content.exception.ResourceNotFoundException;
import com.lingoala.content.mapper.LibraryCarouselMapper;
import com.lingoala.content.repository.LibraryEntryRepository;
import com.lingoala.content.repository.LibraryRepository;
import com.lingoala.gamification.dto.GoalDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class LibraryCarouselServiceImpl implements LibraryCarouselService {

    private final LibraryRepository libraryRepository;
    private final LibraryEntryRepository libraryEntryRepository;
    private final LibraryCarouselMapper libraryCarouselMapper;
    private final GamificationClient gamificationClient;
    private final AccountService accountService;

    protected List<GoalDto> fetchGoals(LanguageCode language, List<String> references) {
        try {
            return gamificationClient.getLibraryContentGoals(language, references);
        } catch (RuntimeException e) {
            log.warn("Gamification service unavailable, returning carousel without goals", e);
            return List.of();
        }
    }

    protected List<LibraryCarouselSlide> toSlides(List<LibraryEntry> found, List<GoalDto> goals) {
        var goalByRef = goals.stream()
                .collect(Collectors.toMap(
                        goal -> Long.parseLong(goal.getDefinition().getReference()),
                        Function.identity()
                ));

        var slides = found.stream()
                .map(entry -> {
                    var goal = goalByRef.getOrDefault(entry.getContent().getId(), null);
                    return LibraryCarouselSlide.builder()
                            .entry(entry)
                            .goal(goal)
                            .build();
                })
                .toList();
        return slides;
    }

    @Override
    public LibraryCarouselDto create(LibraryCarouselDto libraryCarouselDto) {
        var account = accountService.readCurrent();
        var libraryCarousel = libraryCarouselMapper.toEntity(libraryCarouselDto);
        var library = libraryRepository.findById(libraryCarousel.getLibrary().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Library not found"));
        if (!library.isOwnedBy(account)) {
            throw new ForbiddenException("Library not owned by current account: " + library.getId());
        }
        var found = libraryEntryRepository
                .findAllByLibraryOrderByCreatedAtDesc(library)
                .stream()
                .toList();

        var references = found.stream().map(e -> e.getContent().getId().toString()).toList();
        var goals = fetchGoals(library.getLanguage(), references);
        var slides = toSlides(found, goals);
        
        var savedLibraryCarousel = LibraryCarousel.builder()
                .subject(libraryCarousel.getSubject())
                .topic(libraryCarousel.getTopic())
                .slides(slides)
                .build();
        log.info("LibraryCarousel created with.");
        return libraryCarouselMapper.toDto(savedLibraryCarousel);
    }
}