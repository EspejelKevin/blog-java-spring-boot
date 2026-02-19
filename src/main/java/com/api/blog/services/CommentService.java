package com.api.blog.services;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.api.blog.exceptions.ResourceNotFoundException;
import com.api.blog.model.entity.Comment;
import com.api.blog.model.entity.Post;
import com.api.blog.model.entity.User;
import com.api.blog.repositories.CommentRepository;
import com.api.blog.repositories.PostRepository;

@Service
public class CommentService {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;

    public CommentService(CommentRepository commentRepository, PostRepository postRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
    }

    @Transactional
    public Comment createComment(Long postId, Comment comment) {
        Post post = this.postRepository.findById(postId)
            .orElseThrow(() -> new ResourceNotFoundException("post not found with ID: " + postId));

        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (principal instanceof User user) {
            comment.setPost(post);
            comment.setAuthor(user);
            comment.setCreatedAt(LocalDateTime.now());
            comment.setUpdatedAt(LocalDateTime.now());

            return this.commentRepository.save(comment);
        }

        throw new BadCredentialsException("user not authenticated");
    }

    @Transactional(readOnly = true)
    public Page<Comment> getCommentsByPostId(Long postId, int pageNo, int pageSize, String sortBy, String sortDir) {
        if (!this.postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("post not found with ID:" + postId);
        }

        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                    Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);

        Page<Comment> commentsPage = this.commentRepository.findByPostId(postId, pageable);

        return commentsPage;
    }

    @Transactional
    public Comment updateComment(Long id, Comment comment) {
        Comment existingComment = this.commentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("comment not found with ID: " + id));

        existingComment.setContent(comment.getContent());
        existingComment.setUpdatedAt(LocalDateTime.now());

        return this.commentRepository.save(existingComment);
    }

    @Transactional
    public void deleteComment(Long id) {
        if (!this.commentRepository.existsById(id)) {
            throw new ResourceNotFoundException("comment not found with ID: " + id);
        }

        this.commentRepository.deleteById(id);
    }
}
