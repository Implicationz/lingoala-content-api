package com.lingoala.content.dto;

import com.lingoala.content.domain.ContentHistoryEntryType;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentHistoryEntryDto {

    private Long id;
    private ContentHistoryEntryDto history;
    private ContentHistoryEntryType type;
    private Instant createdAt;
    private LibraryContentDto content;

}
