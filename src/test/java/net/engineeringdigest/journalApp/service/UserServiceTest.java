package net.engineeringdigest.journalApp.service;


import net.engineeringdigest.journalApp.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class UserServiceTest {

    private UserRepository userRepository;

    @Test
    public void testFindByUsername() {

        assertNotNull(userRepository.findByUserName("jaydeep"));
    }
}
