package com.api.blog.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.api.blog.exceptions.ResourceNotFoundException;
import com.api.blog.model.entity.Post;
import com.api.blog.model.entity.User;
import com.api.blog.repositories.PostRepository;

@Service
public class PostService {
    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Transactional
    public Post createPost(Post post) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (principal instanceof User user) {
            post.setAuthor(user);

            post.setCreatedAt(LocalDateTime.now());
            post.setUpdatedAt(LocalDateTime.now());

            return this.postRepository.save(post);
        }

        throw new BadCredentialsException("user not authenticated");
    }

    @Transactional(readOnly = true)
    public Page<Post> getAllPosts(int pageNo, int pageSize, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                    Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);

        Page<Post> postsPage = this.postRepository.findAll(pageable);

        return postsPage;
    }

    @Transactional(readOnly = true)
    public List<Post> getPostsByUserId(Long userId) {
        return this.postRepository.findByAuthorId(userId);
    }

    @Transactional(readOnly = true)
    public Post getPostById(Long id) {
        return this.postRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("post not found with ID: " + id));
    }

    @Transactional
    public Post updatePost(Long id, Post post) {
        Post existingPost = this.getPostById(id);

        existingPost.setTitle(post.getTitle());
        existingPost.setContent(post.getContent());
        existingPost.setUpdatedAt(LocalDateTime.now());

        return this.postRepository.save(existingPost);
    }

    @Transactional
    public void deletePost(Long id) {
        if (!this.postRepository.existsById(id)) {
            throw new ResourceNotFoundException("post not found with ID: " + id);
        }
        
        this.postRepository.deleteById(id);
    }
}
