package com.lingoala.content.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.*;
import org.hibernate.annotations.BatchSize;

import java.util.List;

@Entity
@Table(name = "library", uniqueConstraints = @UniqueConstraint(columnNames = {"account_id", "language"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Library extends BaseEntity {

    @ManyToOne(optional = false)
    private Account account;

    @Column(nullable = false)
    private LanguageCode language;
    private String title;

    @BatchSize(size = 30)
    @OneToMany(mappedBy = "library", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LibraryEntry> entries;

    public boolean isOwnedBy(Account viewer) {
        return viewer != null && account != null && viewer.getId() != null && viewer.getId().equals(account.getId());
    }
}