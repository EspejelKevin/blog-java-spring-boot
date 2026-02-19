package com.api.blog.security;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.api.blog.model.entity.User;
import com.api.blog.repositories.CommentRepository;
import com.api.blog.repositories.PostRepository;
import com.api.blog.repositories.UserRepository;

@Component("securityUtils")
public class SecurityUtils {
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;

    public SecurityUtils(PostRepository postRepository,
        CommentRepository commentRepository, UserRepository userRepository) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
    }

    public boolean isPostOwner(Long postId) {
        Long authenticatedUserId = this.getAuthenticatedUserId();

        return this.postRepository.findById(postId)
            .map(post -> post.getAuthor().getId().equals(authenticatedUserId))
            .orElse(false);
    }

    public boolean isCommentOwner(Long commentId) {
        Long authenticatedUserId = this.getAuthenticatedUserId();

        return this.commentRepository.findById(commentId)
            .map(comment -> comment.getAuthor().getId().equals(authenticatedUserId))
            .orElse(false);
    }

    public boolean isUserProfileOwner(Long userId) {
        Long authenticatedUserId = this.getAuthenticatedUserId();

        return authenticatedUserId.equals(userId);
    }

    private Long getAuthenticatedUserId() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        
        if (principal instanceof User user)
            return user.getId();

        throw new BadCredentialsException("user not authenticated");
    }
}
