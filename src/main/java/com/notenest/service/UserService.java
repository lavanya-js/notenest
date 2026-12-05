package com.notenest.service;

import com.notenest.dto.RegisterRequest;
import com.notenest.entity.Role;
import com.notenest.entity.User;
import com.notenest.exception.DuplicateEmailException;
import com.notenest.repository.RoleRepository;
import com.notenest.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private static final String STUDENT_ROLE = "ROLE_STUDENT";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerStudent(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        String fullName = request.fullName().trim();

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException("An account with this email already exists");
        }

        Role studentRole = roleRepository.findByName(STUDENT_ROLE)
                .orElseThrow(() -> new IllegalStateException("Student role is missing from the database"));

        User user = new User(fullName, email, passwordEncoder.encode(request.password()), studentRole);

        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            // two people registered the same email at the same moment
            throw new DuplicateEmailException("An account with this email already exists");
        }
    }
}
