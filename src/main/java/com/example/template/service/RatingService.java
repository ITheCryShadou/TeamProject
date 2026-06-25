package com.example.template.service;

import com.example.template.dto.RatingRequest;
import com.example.template.dto.RatingResponse;
import com.example.template.dto.UserResponse;
import com.example.template.entity.AppUser;
import com.example.template.entity.Item;
import com.example.template.entity.Rating;
import com.example.template.exception.BlockedUserException;
import com.example.template.exception.DuplicateResourceException;
import com.example.template.exception.ResourceNotFoundException;
import com.example.template.repository.ItemRepository;
import com.example.template.repository.RatingRepository;
import com.example.template.repository.UserRepository;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RatingService {

    private final RatingRepository ratingRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    @Transactional
    public RatingResponse create(Long itemId, RatingRequest request, String userEmail) {
        AppUser user = getUser(userEmail);
        if (user.isBlocked()) {
            throw new BlockedUserException("Blocked users cannot rate items");
        }

        Item item = getItem(itemId);
        if (ratingRepository.existsByUserAndItem(user, item)) {
            throw new DuplicateResourceException("User can rate the same item only once");
        }

        Rating rating = Rating.builder()
            .value(request.value())
            .user(user)
            .item(item)
            .build();

        return toResponse(ratingRepository.save(rating));
    }

    @Transactional
    public RatingResponse update(Long itemId, RatingRequest request, String userEmail) {
        AppUser user = getUser(userEmail);
        if (user.isBlocked()) {
            throw new BlockedUserException("Blocked users cannot rate items");
        }

        Item item = getItem(itemId);
        Rating rating = ratingRepository.findByUserAndItem(user, item)
            .orElseThrow(() -> new ResourceNotFoundException("Rating not found for current user and item"));
        rating.setValue(request.value());
        return toResponse(ratingRepository.save(rating));
    }

    @Transactional(readOnly = true)
    public Double getAverageRating(Long itemId) {
        getItem(itemId);
        Double average = ratingRepository.findAverageValueByItemId(itemId);
        return average == null ? 0.0 : average;
    }

    private RatingResponse toResponse(Rating rating) {
        AppUser user = rating.getUser();
        return new RatingResponse(
            rating.getId(),
            rating.getItem().getId(),
            new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.isBlocked(),
                user.getRoles().stream().map(role -> role.getName().name()).collect(Collectors.toSet())
            ),
            rating.getValue(),
            rating.getCreatedAt(),
            rating.getUpdatedAt()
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
