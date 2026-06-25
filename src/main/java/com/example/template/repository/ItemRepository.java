package com.example.template.repository;

import com.example.template.entity.AppUser;
import com.example.template.entity.Category;
import com.example.template.entity.Item;
import com.example.template.enums.ItemStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ItemRepository extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item> {

    List<Item> findAllByUser(AppUser user);

    long countByCategoryAndStatus(Category category, ItemStatus status);

    long countByStatus(ItemStatus status);
}
