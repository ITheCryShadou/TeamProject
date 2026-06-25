package com.example.template.controller;

import com.example.template.dto.RatingRequest;
import com.example.template.dto.RatingResponse;
import com.example.template.service.RatingService;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/items/{itemId}/ratings")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;

    @PostMapping
    public ResponseEntity<RatingResponse> create(
        @PathVariable Long itemId,
        @Valid @RequestBody RatingRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ratingService.create(itemId, request, authentication.getName()));
    }

    @PutMapping
    public ResponseEntity<RatingResponse> update(
        @PathVariable Long itemId,
        @Valid @RequestBody RatingRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(ratingService.update(itemId, request, authentication.getName()));
    }

    @GetMapping("/average")
    public ResponseEntity<Map<String, Object>> average(@PathVariable Long itemId) {
        return ResponseEntity.ok(Map.of(
            "itemId", itemId,
            "averageRating", ratingService.getAverageRating(itemId)
        ));
    }
}
