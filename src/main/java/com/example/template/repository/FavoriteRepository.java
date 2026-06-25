package com.example.template.repository;

import com.example.template.entity.AppUser;
import com.example.template.entity.Favorite;
import com.example.template.entity.Item;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    boolean existsByUserAndItem(AppUser user, Item item);

    Optional<Favorite> findByUserAndItem(AppUser user, Item item);

    List<Favorite> findAllByUser(AppUser user);
}
