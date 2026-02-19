package com.api.blog.controllers;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.api.blog.dto.PaginatedResponseDTO;
import com.api.blog.dto.PostDTO;
import com.api.blog.mappers.PostMapper;
import com.api.blog.model.entity.Post;
import com.api.blog.services.PostService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/posts")
public class PostController {
    private final PostService postService;
    private final PostMapper postMapper;

    public PostController(PostService postService, PostMapper postMapper) {
        this.postService = postService;
        this.postMapper = postMapper;
    }

    @GetMapping
    public ResponseEntity<PaginatedResponseDTO<PostDTO>> getAllPosts(
        @RequestParam(value = "pageNo", defaultValue = "0", required = false) int pageNo,
        @RequestParam(value = "pageSize", defaultValue = "10", required = false) int pageSize,
        @RequestParam(value = "sortBy", defaultValue = "createdAt", required = false) String sortBy,
        @RequestParam(value = "sortDir", defaultValue = "desc", required = false) String sortDir
    ) {
        Page<Post> postsPage = this.postService.getAllPosts(pageNo, pageSize, sortBy, sortDir);

        List<PostDTO> content = postsPage.getContent().stream()
            .map(this.postMapper::mapToDTO)
            .toList();

        PaginatedResponseDTO<PostDTO> response = PaginatedResponseDTO.<PostDTO>builder()
            .content(content)
            .pageNumber(postsPage.getNumber())
            .pageSize(postsPage.getSize())
            .totalElements(postsPage.getTotalElements())
            .totalPages(postsPage.getTotalPages())
            .last(postsPage.isLast())
            .build();
            
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("@securityUtils.isUserProfileOwner(#userId)")
    public ResponseEntity<List<PostDTO>> getPostsByUserId(@PathVariable Long userId) {
        List<Post> posts = this.postService.getPostsByUserId(userId);

        List<PostDTO> postDTOs = posts.stream()
            .map(this.postMapper::mapToDTO)
            .toList();

        return ResponseEntity.ok(postDTOs);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@securityUtils.isPostOwner(#id)")
    public ResponseEntity<PostDTO> getPostById(@PathVariable Long id) {
        Post post = this.postService.getPostById(id);
        
        return ResponseEntity.ok(this.postMapper.mapToDTO(post));
    }

    @PostMapping()
    public ResponseEntity<PostDTO> createPost(@Valid @RequestBody PostDTO postDTO) {
        Post postRequest = this.postMapper.mapToEntity(postDTO);

        Post createdPost = this.postService.createPost(postRequest);

        return new ResponseEntity<>(this.postMapper.mapToDTO(createdPost), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@securityUtils.isPostOwner(#id)")
    public ResponseEntity<PostDTO> updatePost(@PathVariable Long id, @Valid @RequestBody PostDTO postDTO) {
        Post postRequest = this.postMapper.mapToEntity(postDTO);

        Post updatedPost = this.postService.updatePost(id, postRequest);

        return ResponseEntity.ok(this.postMapper.mapToDTO(updatedPost));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@securityUtils.isPostOwner(#id)")
    public ResponseEntity<Void> deletePost(@PathVariable Long id) {
        this.postService.deletePost(id);

        return ResponseEntity.noContent().build();
    }
}
