package com.lingoala.content.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "content_history", uniqueConstraints = @UniqueConstraint(columnNames = {"account_id", "name"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentHistory extends BaseEntity {

    @ManyToOne(optional = false)
    private Account account;

    @Column(nullable = false)
    private String name;

    @Builder.Default
    @OneToMany(mappedBy = "history", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ContentHistoryEntry> entries = new ArrayList<>();

    public boolean isOwnedBy(Account viewer) {
        return viewer != null && account != null && viewer.getId() != null && viewer.getId().equals(account.getId());
    }

    public void linkEntries() {
        entries.forEach(entry -> entry.setHistory(this));
    }
}
