package com.example.template.controller;

import com.example.template.dto.AdminUserResponse;
import com.example.template.dto.ChangeStatusRequest;
import com.example.template.dto.ItemResponse;
import com.example.template.dto.StatisticsResponse;
import com.example.template.service.AdminService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<List<AdminUserResponse>> getUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @PutMapping("/users/{id}/block")
    public ResponseEntity<AdminUserResponse> blockUser(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.blockUser(id));
    }

    @PutMapping("/users/{id}/activate")
    public ResponseEntity<AdminUserResponse> activateUser(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.activateUser(id));
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<Void> deleteAnyItem(@PathVariable Long id) {
        adminService.deleteAnyItem(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/items/{id}/status")
    public ResponseEntity<ItemResponse> changeItemStatus(
        @PathVariable Long id,
        @Valid @RequestBody ChangeStatusRequest request
    ) {
        return ResponseEntity.ok(adminService.changeItemStatus(id, request));
    }

    @GetMapping("/statistics")
    public ResponseEntity<StatisticsResponse> statistics() {
        return ResponseEntity.ok(adminService.getStatistics());
    }
}
