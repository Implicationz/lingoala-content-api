package com.lingoala.content.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentHistoryEntry extends BaseEntity {

    @ManyToOne
    private ContentHistory history;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContentHistoryEntryType type;

    @Column(nullable = false)
    private Instant createdAt;

    @ManyToOne(optional = false)
    private LibraryContent content;

    @PrePersist
    protected void onEntryPersist() {
        if (createdAt == null)
            createdAt = Instant.now();
    }
}
