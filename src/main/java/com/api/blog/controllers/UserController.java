package com.api.blog.controllers;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.api.blog.dto.PaginatedResponseDTO;
import com.api.blog.dto.UserDTO;
import com.api.blog.mappers.UserMapper;
import com.api.blog.model.entity.User;
import com.api.blog.services.UserService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @PostMapping
    public ResponseEntity<UserDTO> register(@Valid @RequestBody UserDTO userDTO) {
        User userRequest = this.userMapper.mapToEntity(userDTO);

        User created = this.userService.createUser(userRequest);

        return new ResponseEntity<>(this.userMapper.mapToDTO(created), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@securityUtils.isUserProfileOwner(#id)")
    public ResponseEntity<UserDTO> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(this.userMapper.mapToDTO(this.userService.getUserById(id)));
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaginatedResponseDTO<UserDTO>> getUsers(
        @RequestParam(value = "pageNo", defaultValue = "0", required = false) int pageNo,
        @RequestParam(value = "pageSize", defaultValue = "10", required = false) int pageSize,
        @RequestParam(value = "sortBy", defaultValue = "email", required = false) String sortBy,
        @RequestParam(value = "sortDir", defaultValue = "desc", required = false) String sortDir
    ) {
        Page<User> usersPage = this.userService.getAllUsers(pageNo, pageSize, sortBy, sortDir);

        List<UserDTO> content = usersPage.getContent().stream()
            .map(this.userMapper::mapToDTO)
            .toList();

        PaginatedResponseDTO<UserDTO> response = PaginatedResponseDTO.<UserDTO>builder()
            .content(content)
            .pageNumber(usersPage.getNumber())
            .pageSize(usersPage.getSize())
            .totalElements(usersPage.getTotalElements())
            .totalPages(usersPage.getTotalPages())
            .last(usersPage.isLast())
            .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@securityUtils.isUserProfileOwner(#id)")
    public ResponseEntity<UserDTO> updateUser(@PathVariable Long id, @Valid @RequestBody UserDTO userDTO) {
        User userRequest = this.userMapper.mapToEntity(userDTO);

        User updatedUser = this.userService.updateUser(id, userRequest);

        return ResponseEntity.ok(this.userMapper.mapToDTO(updatedUser));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@securityUtils.isUserProfileOwner(#id)")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        this.userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }
}
