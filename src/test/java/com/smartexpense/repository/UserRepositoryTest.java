package com.smartexpense.repository;

import com.smartexpense.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void testFindByEmail() {
        User user = User.builder()
                .name("Test User")
                .email("findme@example.com")
                .password("encodedPassword")
                .role(User.Role.ROLE_USER)
                .enabled(true)
                .build();
        userRepository.save(user);

        Optional<User> found = userRepository.findByEmail("findme@example.com");

        assertTrue(found.isPresent());
        assertEquals("Test User", found.get().getName());
        assertEquals("findme@example.com", found.get().getEmail());
    }

    @Test
    void testFindByEmail_NotFound() {
        Optional<User> found = userRepository.findByEmail("nonexistent@example.com");

        assertFalse(found.isPresent());
    }

    @Test
    void testExistsByEmail() {
        User user = User.builder()
                .name("Existing User")
                .email("exists@example.com")
                .password("encodedPassword")
                .role(User.Role.ROLE_USER)
                .enabled(true)
                .build();
        userRepository.save(user);

        assertTrue(userRepository.existsByEmail("exists@example.com"));
    }

    @Test
    void testExistsByEmail_False() {
        assertFalse(userRepository.existsByEmail("notexists@example.com"));
    }
}
