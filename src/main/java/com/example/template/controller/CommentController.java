package com.example.template.controller;

import com.example.template.dto.CommentRequest;
import com.example.template.dto.CommentResponse;
import com.example.template.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/items/{itemId}/comments")
    public ResponseEntity<CommentResponse> create(
        @PathVariable Long itemId,
        @Valid @RequestBody CommentRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(commentService.create(itemId, request, authentication.getName()));
    }

    @PutMapping("/comments/{commentId}")
    public ResponseEntity<CommentResponse> update(
        @PathVariable Long commentId,
        @Valid @RequestBody CommentRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(commentService.update(commentId, request, authentication.getName()));
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Void> delete(@PathVariable Long commentId, Authentication authentication) {
        commentService.delete(commentId, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
