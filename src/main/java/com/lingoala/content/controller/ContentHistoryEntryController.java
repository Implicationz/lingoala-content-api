package com.lingoala.content.controller;

import com.lingoala.content.dto.ContentHistoryEntryDto;
import com.lingoala.content.service.ContentHistoryEntryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/content-history-entry")
@RequiredArgsConstructor
@Tag(name = "ContentHistoryEntry API")
public class ContentHistoryEntryController {

    private final ContentHistoryEntryService contentHistoryEntryService;

    @PostMapping
    public ResponseEntity<ContentHistoryEntryDto> create(@RequestBody @Valid ContentHistoryEntryDto contentHistoryEntry) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contentHistoryEntryService.create(contentHistoryEntry));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContentHistoryEntryDto> readById(@PathVariable Long id) {
        return ResponseEntity.ok(contentHistoryEntryService.readById(id));
    }

    @GetMapping
    public ResponseEntity<List<ContentHistoryEntryDto>> readAll() {
        return ResponseEntity.ok(contentHistoryEntryService.readAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContentHistoryEntryDto> update(@PathVariable Long id, @RequestBody @Valid ContentHistoryEntryDto contentHistoryEntry) {
        return ResponseEntity.ok(contentHistoryEntryService.update(id, contentHistoryEntry));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        contentHistoryEntryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
