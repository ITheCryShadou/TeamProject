package com.example.template.service;

import com.example.template.dto.FavoriteResponse;
import com.example.template.entity.AppUser;
import com.example.template.entity.Favorite;
import com.example.template.entity.Item;
import com.example.template.exception.BlockedUserException;
import com.example.template.exception.DuplicateResourceException;
import com.example.template.exception.ResourceNotFoundException;
import com.example.template.repository.FavoriteRepository;
import com.example.template.repository.ItemRepository;
import com.example.template.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final ItemService itemService;

    @Transactional
    public FavoriteResponse add(Long itemId, String userEmail) {
        AppUser user = getUser(userEmail);
        if (user.isBlocked()) {
            throw new BlockedUserException("Blocked users cannot add favorites");
        }

        Item item = getItem(itemId);
        if (favoriteRepository.existsByUserAndItem(user, item)) {
            throw new DuplicateResourceException("Item is already in favorites");
        }

        Favorite favorite = Favorite.builder()
            .item(item)
            .user(user)
            .build();

        return toResponse(favoriteRepository.save(favorite));
    }

    @Transactional
    public void remove(Long itemId, String userEmail) {
        AppUser user = getUser(userEmail);
        Item item = getItem(itemId);
        Favorite favorite = favoriteRepository.findByUserAndItem(user, item)
            .orElseThrow(() -> new ResourceNotFoundException("Favorite not found for current user and item"));
        favoriteRepository.delete(favorite);
    }

    @Transactional(readOnly = true)
    public List<FavoriteResponse> getMyFavorites(String userEmail) {
        AppUser user = getUser(userEmail);
        return favoriteRepository.findAllByUser(user).stream()
            .map(this::toResponse)
            .toList();
    }

    private FavoriteResponse toResponse(Favorite favorite) {
        return new FavoriteResponse(
            favorite.getId(),
            itemService.toResponse(favorite.getItem()),
            favorite.getCreatedAt()
        );
    }

    private Item getItem(Long id) {
        return itemRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Item", id));
    }

    private AppUser getUser(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }
}
