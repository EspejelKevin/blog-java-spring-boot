package com.api.blog.mappers;

import org.springframework.stereotype.Component;

import com.api.blog.dto.PostDTO;
import com.api.blog.dto.UserDTO;
import com.api.blog.model.entity.Post;
import com.api.blog.model.entity.User;

@Component
public class PostMapper {
    public PostDTO mapToDTO(Post post) {
        if (post == null) return null;

        PostDTO dto = new PostDTO();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());
        dto.setCreatedAt(post.getCreatedAt());
        dto.setUpdatedAt(post.getUpdatedAt());

        if (post.getAuthor() != null) {
            UserDTO userDTO = this.mapToUserDTO(post.getAuthor());
            dto.setAuthor(userDTO);
        }

        return dto;
    }

    private UserDTO mapToUserDTO(User user) {
        UserDTO userDTO = new UserDTO();
        userDTO.setId(user.getId());
        userDTO.setUsername(user.getUsername());
        userDTO.setEmail(user.getEmail());

        return userDTO;
    }

    public Post mapToEntity(PostDTO postDTO) {
        Post post = new Post();
        post.setTitle(postDTO.getTitle());
        post.setContent(postDTO.getContent());

        return post;
    }
}
