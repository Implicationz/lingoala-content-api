package com.lingoala.content.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentHistoryDto {

    private Long id;
    private AccountDto account;
    private String name;
    @Builder.Default
    private List<ContentHistoryEntryDto> entries = new ArrayList<>();

}
