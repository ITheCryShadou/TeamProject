package com.example.template.service;

import com.example.template.dto.AdminUserResponse;
import com.example.template.dto.ChangeStatusRequest;
import com.example.template.dto.ItemResponse;
import com.example.template.dto.StatisticsResponse;
import com.example.template.entity.AppUser;
import com.example.template.entity.Item;
import com.example.template.exception.ResourceNotFoundException;
import com.example.template.repository.CommentRepository;
import com.example.template.repository.ItemRepository;
import com.example.template.repository.RatingRepository;
import com.example.template.repository.UserRepository;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final CommentRepository commentRepository;
    private final RatingRepository ratingRepository;
    private final ItemService itemService;

    @Transactional(readOnly = true)
    public List<AdminUserResponse> getAllUsers() {
        return userRepository.findAll().stream()
            .map(this::toAdminUserResponse)
            .toList();
    }

    @Transactional
    public AdminUserResponse blockUser(Long id) {
        AppUser user = getUser(id);
        user.setBlocked(true);
        return toAdminUserResponse(userRepository.save(user));
    }

    @Transactional
    public AdminUserResponse activateUser(Long id) {
        AppUser user = getUser(id);
        user.setBlocked(false);
        return toAdminUserResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteAnyItem(Long id) {
        Item item = getItem(id);
        itemRepository.delete(item);
    }

    @Transactional
    public ItemResponse changeItemStatus(Long id, ChangeStatusRequest request) {
        Item item = getItem(id);
        item.setStatus(request.status());
        return itemService.toResponse(itemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public StatisticsResponse getStatistics() {
        Double averageRating = ratingRepository.findGlobalAverage();
        return new StatisticsResponse(
            userRepository.count(),
            itemRepository.count(),
            commentRepository.count(),
            averageRating == null ? 0.0 : averageRating
        );
    }

    private AppUser getUser(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    private Item getItem(Long id) {
        return itemRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Item", id));
    }

    private AdminUserResponse toAdminUserResponse(AppUser user) {
        return new AdminUserResponse(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.isBlocked(),
            user.getRoles().stream().map(role -> role.getName().name()).collect(Collectors.toSet()),
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }
}
