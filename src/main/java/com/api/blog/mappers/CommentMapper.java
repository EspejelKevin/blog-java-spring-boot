package com.api.blog.mappers;

import org.springframework.stereotype.Component;

import com.api.blog.dto.CommentDTO;
import com.api.blog.dto.UserDTO;
import com.api.blog.model.entity.Comment;
import com.api.blog.model.entity.User;

@Component
public class CommentMapper {
    public CommentDTO mapToDTO(Comment comment) {
        if (comment == null) return null;

        CommentDTO dto = new CommentDTO();
        dto.setId(comment.getId());
        dto.setContent(comment.getContent());
        dto.setCreatedAt(comment.getCreatedAt());
        dto.setUpdatedAt(comment.getUpdatedAt());

        if (comment.getAuthor() != null) {
            dto.setAuthor(mapToUserDTO(comment.getAuthor()));
        }

        return dto;
    }

    public Comment mapToEntity(CommentDTO dto) {
        if (dto == null) return null;

        Comment comment = new Comment();
        comment.setContent(dto.getContent());

        return comment;
    }

    private UserDTO mapToUserDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());

        return dto;
    }
}
