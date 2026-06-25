package com.example.template.service;

import com.example.template.dto.CategoryResponse;
import com.example.template.dto.ItemCreateRequest;
import com.example.template.dto.ItemFilterRequest;
import com.example.template.dto.ItemResponse;
import com.example.template.dto.ItemUpdateRequest;
import com.example.template.dto.UserResponse;
import com.example.template.entity.AppUser;
import com.example.template.entity.Category;
import com.example.template.entity.Item;
import com.example.template.enums.ItemStatus;
import com.example.template.exception.BlockedUserException;
import com.example.template.exception.ForbiddenException;
import com.example.template.exception.ResourceNotFoundException;
import com.example.template.repository.CategoryRepository;
import com.example.template.repository.ItemRepository;
import com.example.template.repository.RatingRepository;
import com.example.template.repository.UserRepository;
import com.example.template.specification.ItemSpecification;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ItemService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "title", "createdAt", "updatedAt", "status");

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final RatingRepository ratingRepository;

    @Transactional
    public ItemResponse createItem(ItemCreateRequest request, String userEmail) {
        AppUser user = getUser(userEmail);
        ensureUserIsNotBlocked(user);
        Category category = getCategory(request.categoryId());

        Item item = Item.builder()
            .title(request.title())
            .description(request.description())
            .status(ItemStatus.ACTIVE)
            .user(user)
            .category(category)
            .build();

        return toResponse(itemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public Page<ItemResponse> getAllItems(
        ItemFilterRequest filter,
        int page,
        int size,
        String sortBy,
        String sortDirection
    ) {
        Pageable pageable = PageRequest.of(
            Math.max(page, 0),
            Math.min(Math.max(size, 1), 100),
            Sort.by(resolveDirection(sortDirection), resolveSortField(sortBy))
        );
        return itemRepository.findAll(ItemSpecification.filter(filter), pageable)
            .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ItemResponse getItemById(Long id) {
        return toResponse(getItem(id));
    }

    @Transactional(readOnly = true)
    public List<ItemResponse> getMyItems(String userEmail) {
        AppUser user = getUser(userEmail);
        return itemRepository.findAllByUser(user).stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public ItemResponse updateItem(Long id, ItemUpdateRequest request, String userEmail) {
        Item item = getItem(id);
        AppUser currentUser = getUser(userEmail);
        ensureOwnerOrAdmin(item, currentUser);

        if (request.title() != null && !request.title().isBlank()) {
            item.setTitle(request.title());
        }
        if (request.description() != null && !request.description().isBlank()) {
            item.setDescription(request.description());
        }
        if (request.categoryId() != null) {
            item.setCategory(getCategory(request.categoryId()));
        }

        return toResponse(itemRepository.save(item));
    }

    @Transactional
    public void archiveItem(Long id, String userEmail) {
        Item item = getItem(id);
        AppUser currentUser = getUser(userEmail);
        ensureOwnerOrAdmin(item, currentUser);
        item.setStatus(ItemStatus.ARCHIVED);
        itemRepository.save(item);
    }

    public ItemResponse toResponse(Item item) {
        Double averageRating = ratingRepository.findAverageValueByItemId(item.getId());
        return new ItemResponse(
            item.getId(),
            item.getTitle(),
            item.getDescription(),
            item.getStatus(),
            new CategoryResponse(
                item.getCategory().getId(),
                item.getCategory().getName(),
                item.getCategory().getDescription(),
                item.getCategory().getStatus()
            ),
            toUserResponse(item.getUser()),
            averageRating == null ? 0.0 : averageRating,
            item.getComments().size(),
            item.getCreatedAt(),
            item.getUpdatedAt()
        );
    }

    private Item getItem(Long id) {
        return itemRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Item", id));
    }

    private Category getCategory(Long id) {
        return categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }

    private AppUser getUser(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private void ensureUserIsNotBlocked(AppUser user) {
        if (user.isBlocked()) {
            throw new BlockedUserException("Blocked users cannot create items");
        }
    }

    private void ensureOwnerOrAdmin(Item item, AppUser currentUser) {
        if (!item.getUser().getId().equals(currentUser.getId()) && !currentUser.isAdmin()) {
            throw new ForbiddenException("You can update or delete only your own items");
        }
    }

    private Sort.Direction resolveDirection(String sortDirection) {
        return "asc".equalsIgnoreCase(sortDirection) ? Sort.Direction.ASC : Sort.Direction.DESC;
    }

    private String resolveSortField(String sortBy) {
        return ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "createdAt";
    }

    private UserResponse toUserResponse(AppUser user) {
        return new UserResponse(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.isBlocked(),
            user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet())
        );
    }
}
