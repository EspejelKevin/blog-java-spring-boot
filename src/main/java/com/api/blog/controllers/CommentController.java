package com.api.blog.controllers;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.api.blog.dto.CommentDTO;
import com.api.blog.dto.PaginatedResponseDTO;
import com.api.blog.mappers.CommentMapper;
import com.api.blog.model.entity.Comment;
import com.api.blog.services.CommentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/comments")
public class CommentController {
    private final CommentService commentService;
    private final CommentMapper commentMapper;

    public CommentController(CommentService commentService, CommentMapper commentMapper) {
        this.commentService = commentService;
        this.commentMapper = commentMapper;
    }

    @PostMapping("/post/{postId}")
    public ResponseEntity<CommentDTO> createComment(
            @PathVariable Long postId,
            @Valid @RequestBody CommentDTO commentDTO) {
        Comment commentRequest = this.commentMapper.mapToEntity(commentDTO);
        
        Comment createdComment = this.commentService.createComment(postId, commentRequest);

        return new ResponseEntity<>(this.commentMapper.mapToDTO(createdComment), HttpStatus.CREATED);
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<PaginatedResponseDTO<CommentDTO>> getCommentsByPost(
        @PathVariable Long postId,
        @RequestParam(value = "pageNo", defaultValue = "0", required = false) int pageNo,
        @RequestParam(value = "pageSize", defaultValue = "10", required = false) int pageSize,
        @RequestParam(value = "sortBy", defaultValue = "createdAt", required = false) String sortBy,
        @RequestParam(value = "sortDir", defaultValue = "desc", required = false) String sortDir
    ) {
        Page<Comment> commentsPage = this.commentService.getCommentsByPostId(postId, pageNo, pageSize, sortBy, sortDir);
        
        List<CommentDTO> content = commentsPage.getContent().stream()
            .map(this.commentMapper::mapToDTO)
            .toList();

        PaginatedResponseDTO<CommentDTO> response = PaginatedResponseDTO.<CommentDTO>builder()
            .content(content)
            .pageNumber(commentsPage.getNumber())
            .pageSize(commentsPage.getSize())
            .totalElements(commentsPage.getTotalElements())
            .totalPages(commentsPage.getTotalPages())
            .last(commentsPage.isLast())
            .build();
            
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@securityUtils.isCommentOwner(#id)")
    public ResponseEntity<CommentDTO> updateComment(@PathVariable Long id, @Valid @RequestBody CommentDTO commentDTO) {
        Comment commentRequest = this.commentMapper.mapToEntity(commentDTO);
        
        Comment updatedComment = this.commentService.updateComment(id, commentRequest);

        return ResponseEntity.ok(this.commentMapper.mapToDTO(updatedComment));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@securityUtils.isCommentOwner(#id)")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id) {
        this.commentService.deleteComment(id);

        return ResponseEntity.noContent().build();
    }
}
