package com.example.template.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.template.dto.ItemUpdateRequest;
import com.example.template.entity.AppUser;
import com.example.template.entity.Item;
import com.example.template.entity.Role;
import com.example.template.enums.RoleName;
import com.example.template.exception.ForbiddenException;
import com.example.template.repository.CategoryRepository;
import com.example.template.repository.ItemRepository;
import com.example.template.repository.RatingRepository;
import com.example.template.repository.UserRepository;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private ItemService itemService;

    @Test
    void userCannotUpdateAnotherUsersItem() {
        Role userRole = Role.builder().name(RoleName.USER).build();
        AppUser owner = AppUser.builder()
            .id(1L)
            .email("owner@example.com")
            .roles(Set.of(userRole))
            .build();
        AppUser otherUser = AppUser.builder()
            .id(2L)
            .email("other@example.com")
            .roles(Set.of(userRole))
            .build();
        Item item = Item.builder()
            .id(10L)
            .title("Original")
            .description("Original description")
            .user(owner)
            .build();

        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(userRepository.findByEmail("other@example.com")).thenReturn(Optional.of(otherUser));

        assertThatThrownBy(() ->
            itemService.updateItem(10L, new ItemUpdateRequest("Changed", "Changed description", null), "other@example.com")
        )
            .isInstanceOf(ForbiddenException.class)
            .hasMessageContaining("own items");

        verify(itemRepository, never()).save(any());
    }
}
