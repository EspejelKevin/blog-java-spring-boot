package com.api.blog.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PostDTO {
    private Long id;

    @NotBlank(message = "title is required")
    @Size(min = 5, max = 100, message = "title len must be between 5 and 100 characters")
    private String title;

    @NotBlank(message = "content is required")
    @Size(min = 10, message = "content len minimum is 10 characters")
    private String content;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private UserDTO author;
}
