package com.lingoala.content.mapper;

import com.lingoala.content.domain.ContentHistory;
import com.lingoala.content.domain.ContentHistoryEntry;
import com.lingoala.content.domain.LibraryContent;
import com.lingoala.content.dto.ContentHistoryDto;
import com.lingoala.content.dto.ContentHistoryEntryDto;
import com.lingoala.content.dto.LibraryContentDto;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface ContentHistoryEntryMapper {

    ContentHistoryEntryDto toDto(ContentHistoryEntry contentHistoryEntry);
    ContentHistoryEntry toEntity(ContentHistoryEntryDto contentHistoryEntryDto);

    @Mapping(target = "entries", ignore = true)
    ContentHistoryDto toDto(ContentHistory contentHistory);
    @Mapping(target = "entries", ignore = true)
    ContentHistory toEntity(ContentHistoryDto contentHistoryDto);

    @Mapping(target = "parts", ignore = true)
    @Mapping(target = "partOf", ignore = true)
    LibraryContentDto toDto(LibraryContent libraryContent);
    @Mapping(target = "parts", ignore = true)
    @Mapping(target = "partOf", ignore = true)
    LibraryContent toEntity(LibraryContentDto libraryContentDto);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "history", ignore = true)
    @Mapping(target = "content", ignore = true)
    void updateEntityFromDto(ContentHistoryEntryDto contentHistoryEntryDto, @MappingTarget ContentHistoryEntry contentHistoryEntry);
}
