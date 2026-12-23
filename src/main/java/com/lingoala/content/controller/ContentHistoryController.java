package com.lingoala.content.controller;

import com.lingoala.content.dto.ContentHistoryDto;
import com.lingoala.content.service.ContentHistoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/content-history")
@RequiredArgsConstructor
@Tag(name = "ContentHistory API")
public class ContentHistoryController {

    private final ContentHistoryService contentHistoryService;

    @PostMapping
    public ResponseEntity<ContentHistoryDto> create(@RequestBody @Valid ContentHistoryDto contentHistory) {
        var result = contentHistoryService.findOrCreate(contentHistory);
        var status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(result.value());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContentHistoryDto> readById(@PathVariable Long id) {
        return ResponseEntity.ok(contentHistoryService.readById(id));
    }

    @GetMapping
    public ResponseEntity<List<ContentHistoryDto>> readAll() {
        return ResponseEntity.ok(contentHistoryService.readAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContentHistoryDto> update(@PathVariable Long id, @RequestBody @Valid ContentHistoryDto contentHistory) {
        return ResponseEntity.ok(contentHistoryService.update(id, contentHistory));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        contentHistoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
