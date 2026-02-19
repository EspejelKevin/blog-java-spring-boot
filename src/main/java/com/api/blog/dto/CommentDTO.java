package com.api.blog.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CommentDTO {
    private Long id;

    @NotBlank(message = "content is required")
    @Size(max = 500, message = "content len maximum is 500 characters")
    private String content;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private UserDTO author;
}
