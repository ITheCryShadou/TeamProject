package com.example.template.repository;

import com.example.template.entity.AppUser;
import com.example.template.entity.Comment;
import com.example.template.entity.Item;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findAllByUser(AppUser user);

    List<Comment> findAllByItem(Item item);
}
