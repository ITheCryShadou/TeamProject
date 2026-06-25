package com.example.template.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.template.dto.RatingRequest;
import com.example.template.entity.AppUser;
import com.example.template.entity.Item;
import com.example.template.entity.Role;
import com.example.template.enums.RoleName;
import com.example.template.exception.DuplicateResourceException;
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
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RatingService ratingService;

    @Test
    void userCannotRateSameItemTwice() {
        Role userRole = Role.builder().name(RoleName.USER).build();
        AppUser user = AppUser.builder()
            .id(1L)
            .email("user@example.com")
            .roles(Set.of(userRole))
            .blocked(false)
            .build();
        Item item = Item.builder().id(10L).build();

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(ratingRepository.existsByUserAndItem(user, item)).thenReturn(true);

        assertThatThrownBy(() -> ratingService.create(10L, new RatingRequest(5), "user@example.com"))
            .isInstanceOf(DuplicateResourceException.class)
            .hasMessageContaining("only once");

        verify(ratingRepository, never()).save(any());
    }
}
