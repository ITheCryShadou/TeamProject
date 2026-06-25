package com.example.template.controller;

import com.example.template.dto.FavoriteResponse;
import com.example.template.service.FavoriteService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping("/items/{itemId}/favorites")
    public ResponseEntity<FavoriteResponse> add(@PathVariable Long itemId, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(favoriteService.add(itemId, authentication.getName()));
    }

    @DeleteMapping("/items/{itemId}/favorites")
    public ResponseEntity<Void> remove(@PathVariable Long itemId, Authentication authentication) {
        favoriteService.remove(itemId, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/favorites/my")
    public ResponseEntity<List<FavoriteResponse>> myFavorites(Authentication authentication) {
        return ResponseEntity.ok(favoriteService.getMyFavorites(authentication.getName()));
    }
}
