package com.api.blog.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.api.blog.exceptions.ResourceAlreadyExistsException;
import com.api.blog.exceptions.ResourceNotFoundException;
import com.api.blog.model.entity.User;
import com.api.blog.repositories.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User createUser(User user) {
        if (this.userRepository.existsByEmail(user.getEmail())) {
            throw new ResourceAlreadyExistsException("user already exists with email: " + user.getEmail());
        }

        String passwordHashed = this.passwordEncoder.encode(user.getPassword());
        user.setPassword(passwordHashed);

        return this.userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return this.userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("user not found with ID:" + id));
    }

    @Transactional(readOnly = true)
    public Page<User> getAllUsers(int pageNo, int pageSize, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                    Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);

        Page<User> usersPage = this.userRepository.findAll(pageable);

        return usersPage;
    }

    @Transactional
    public User updateUser(Long id, User userDetails) {
        User user = this.getUserById(id);

        user.setUsername(userDetails.getUsername());
        user.setEmail(userDetails.getEmail());

        return this.userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!this.userRepository.existsById(id)) {
            throw new ResourceNotFoundException("user not found with ID: " + id);
        }

        this.userRepository.deleteById(id);
    }
}
