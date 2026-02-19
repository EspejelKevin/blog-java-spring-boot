package com.api.blog.mappers;

import org.springframework.stereotype.Component;

import com.api.blog.dto.UserDTO;
import com.api.blog.model.entity.User;

@Component
public class UserMapper {
    public UserDTO mapToDTO(User user) {
        if (user == null) return null;

        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());

        return dto;
    }

    public User mapToEntity(UserDTO dto) {
        if (dto == null) return null;

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());

        return user;
    }
}
