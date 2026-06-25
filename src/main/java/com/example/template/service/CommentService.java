package com.example.template.service;

import com.example.template.dto.CommentRequest;
import com.example.template.dto.CommentResponse;
import com.example.template.dto.UserResponse;
import com.example.template.entity.AppUser;
import com.example.template.entity.Comment;
import com.example.template.entity.Item;
import com.example.template.enums.ItemStatus;
import com.example.template.exception.BadRequestException;
import com.example.template.exception.BlockedUserException;
import com.example.template.exception.ForbiddenException;
import com.example.template.exception.ResourceNotFoundException;
import com.example.template.repository.CommentRepository;
import com.example.template.repository.ItemRepository;
import com.example.template.repository.UserRepository;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    @Transactional
    public CommentResponse create(Long itemId, CommentRequest request, String userEmail) {
        AppUser user = getUser(userEmail);
        if (user.isBlocked()) {
            throw new BlockedUserException("Blocked users cannot comment");
        }

        Item item = getItem(itemId);
        if (item.getStatus() != ItemStatus.ACTIVE) {
            throw new BadRequestException("Only active items can be commented");
        }

        Comment comment = Comment.builder()
            .content(request.content())
            .item(item)
            .user(user)
            .build();

        return toResponse(commentRepository.save(comment));
    }

    @Transactional
    public CommentResponse update(Long commentId, CommentRequest request, String userEmail) {
        Comment comment = getComment(commentId);
        AppUser currentUser = getUser(userEmail);
        ensureAuthorOrAdmin(comment, currentUser);
        comment.setContent(request.content());
        return toResponse(commentRepository.save(comment));
    }

    @Transactional
    public void delete(Long commentId, String userEmail) {
        Comment comment = getComment(commentId);
        AppUser currentUser = getUser(userEmail);
        ensureAuthorOrAdmin(comment, currentUser);
        commentRepository.delete(comment);
    }

    private CommentResponse toResponse(Comment comment) {
        return new CommentResponse(
            comment.getId(),
            comment.getContent(),
            comment.getItem().getId(),
            toUserResponse(comment.getUser()),
            comment.getCreatedAt(),
            comment.getUpdatedAt()
        );
    }

    private Comment getComment(Long id) {
        return commentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Comment", id));
    }

    private Item getItem(Long id) {
        return itemRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Item", id));
    }

    private AppUser getUser(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private void ensureAuthorOrAdmin(Comment comment, AppUser currentUser) {
        if (!comment.getUser().getId().equals(currentUser.getId()) && !currentUser.isAdmin()) {
            throw new ForbiddenException("You can update or delete only your own comments");
        }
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
