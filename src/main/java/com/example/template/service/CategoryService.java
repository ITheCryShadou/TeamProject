package com.example.template.service;

import com.example.template.dto.CategoryRequest;
import com.example.template.dto.CategoryResponse;
import com.example.template.entity.Category;
import com.example.template.enums.ItemStatus;
import com.example.template.exception.BadRequestException;
import com.example.template.exception.DuplicateResourceException;
import com.example.template.exception.ResourceNotFoundException;
import com.example.template.repository.CategoryRepository;
import com.example.template.repository.ItemRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> getActiveCategories() {
        return categoryRepository.findAllByStatus(ItemStatus.ACTIVE).stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("Category already exists");
        }

        Category category = Category.builder()
            .name(request.name())
            .description(request.description())
            .status(request.status() == null ? ItemStatus.ACTIVE : request.status())
            .build();

        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = getCategory(id);
        if (!category.getName().equals(request.name()) && categoryRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("Category already exists");
        }

        category.setName(request.name());
        category.setDescription(request.description());
        if (request.status() != null) {
            category.setStatus(request.status());
        }

        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public void delete(Long id) {
        Category category = getCategory(id);
        long activeItemCount = itemRepository.countByCategoryAndStatus(category, ItemStatus.ACTIVE);
        if (activeItemCount > 0) {
            throw new BadRequestException("Category cannot be deleted while it has active items");
        }
        categoryRepository.delete(category);
    }

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
            category.getId(),
            category.getName(),
            category.getDescription(),
            category.getStatus()
        );
    }

    private Category getCategory(Long id) {
        return categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }
}
