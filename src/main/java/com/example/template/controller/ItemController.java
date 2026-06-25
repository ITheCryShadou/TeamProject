package com.example.template.controller;

import com.example.template.dto.ItemCreateRequest;
import com.example.template.dto.ItemFilterRequest;
import com.example.template.dto.ItemResponse;
import com.example.template.dto.ItemUpdateRequest;
import com.example.template.enums.ItemStatus;
import com.example.template.service.ItemService;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @GetMapping
    public ResponseEntity<Page<ItemResponse>> getItems(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "createdAt") String sortBy,
        @RequestParam(defaultValue = "desc") String sortDirection,
        @RequestParam(required = false) Long categoryId,
        @RequestParam(required = false) Long userId,
        @RequestParam(required = false) ItemStatus status,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) Integer minRating,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdAfter,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdBefore
    ) {
        ItemFilterRequest filter = new ItemFilterRequest(
            categoryId,
            userId,
            status,
            keyword,
            minRating,
            createdAfter,
            createdBefore
        );
        return ResponseEntity.ok(itemService.getAllItems(filter, page, size, sortBy, sortDirection));
    }

    @GetMapping("/my")
    public ResponseEntity<List<ItemResponse>> getMyItems(Authentication authentication) {
        return ResponseEntity.ok(itemService.getMyItems(authentication.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemResponse> getItem(@PathVariable Long id) {
        return ResponseEntity.ok(itemService.getItemById(id));
    }

    @PostMapping
    public ResponseEntity<ItemResponse> createItem(
        @Valid @RequestBody ItemCreateRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(itemService.createItem(request, authentication.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ItemResponse> updateItem(
        @PathVariable Long id,
        @Valid @RequestBody ItemUpdateRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(itemService.updateItem(id, request, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id, Authentication authentication) {
        itemService.archiveItem(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
