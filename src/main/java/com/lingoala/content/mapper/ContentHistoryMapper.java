package com.lingoala.content.mapper;

import com.lingoala.content.domain.ContentHistory;
import com.lingoala.content.domain.ContentHistoryEntry;
import com.lingoala.content.domain.LibraryContent;
import com.lingoala.content.dto.ContentHistoryDto;
import com.lingoala.content.dto.ContentHistoryEntryDto;
import com.lingoala.content.dto.LibraryContentDto;
import org.mapstruct.AfterMapping;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true), uses = {AccountMapper.class})
public interface ContentHistoryMapper {

    @Mapping(target = "entries", ignore = true)
    ContentHistoryDto toDto(ContentHistory contentHistory);
    ContentHistory toEntity(ContentHistoryDto contentHistoryDto);

    @AfterMapping
    default void linkEntries(@MappingTarget ContentHistory contentHistory) {
        contentHistory.linkEntries();
    }

    @Mapping(target = "history", ignore = true)
    ContentHistoryEntryDto toDto(ContentHistoryEntry contentHistoryEntry);
    @Mapping(target = "history", ignore = true)
    ContentHistoryEntry toEntity(ContentHistoryEntryDto contentHistoryEntryDto);

    @Mapping(target = "parts", ignore = true)
    @Mapping(target = "partOf", ignore = true)
    LibraryContentDto toDto(LibraryContent libraryContent);
    @Mapping(target = "parts", ignore = true)
    @Mapping(target = "partOf", ignore = true)
    LibraryContent toEntity(LibraryContentDto libraryContentDto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "account", ignore = true)
    @Mapping(target = "entries", ignore = true)
    void updateEntityFromDto(ContentHistoryDto contentHistoryDto, @MappingTarget ContentHistory contentHistory);
}
