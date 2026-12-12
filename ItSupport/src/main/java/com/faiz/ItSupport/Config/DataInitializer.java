package com.faiz.ItSupport.Config;

import com.faiz.ItSupport.Entity.Category;
import com.faiz.ItSupport.Entity.Role;
import com.faiz.ItSupport.Entity.User;
import com.faiz.ItSupport.Repository.CategoryRepository;
import com.faiz.ItSupport.Repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, CategoryRepository categoryRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@itsupport.com")) {
            User admin = new User();
            admin.setFullName("System Admin");
            admin.setEmail("admin@itsupport.com");
            admin.setPassword(passwordEncoder.encode("Admin@123"));  // change after first run
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }
        if (categoryRepository.count() == 0) {
            for (String name : new String[]{"Hardware", "Software", "Network", "Email", "Printer"}) {
                categoryRepository.save(new Category(name));
            }
        }
    }
}