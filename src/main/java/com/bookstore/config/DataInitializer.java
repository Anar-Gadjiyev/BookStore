package com.bookstore.config;

import com.bookstore.model.AppUser;
import com.bookstore.model.Book;
import com.bookstore.model.Category;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CategoryRepository;
import com.bookstore.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(
            UserRepository userRepository,
            BookRepository bookRepository,
            CategoryRepository categoryRepository,
            PasswordEncoder encoder) {
        return args -> {

            // ── Users ──────────────────────────────────────────────────
            if (userRepository.findByUsername("admin").isEmpty()) {
                AppUser admin = new AppUser();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("admin123"));
                admin.setRole("ROLE_ADMIN");
                userRepository.save(admin);
            }
            if (userRepository.findByUsername("user").isEmpty()) {
                AppUser user = new AppUser();
                user.setUsername("user");
                user.setPassword(encoder.encode("user123"));
                user.setRole("ROLE_USER");
                userRepository.save(user);
            }

            // ── Seed books only once ───────────────────────────────────
            if (bookRepository.count() == 0) {

                // Categories
                Category programming = new Category();
                programming.setName("Programming");
                categoryRepository.save(programming);

                Category architecture = new Category();
                architecture.setName("Architecture");
                categoryRepository.save(architecture);

                Category java = new Category();
                java.setName("Java");
                categoryRepository.save(java);

                // Books
                save(bookRepository, "Clean Code",              14.99, "clean_code.jpg",            programming);
                save(bookRepository, "Design Patterns",         19.99, "design_patterns.jpg",       architecture);
                save(bookRepository, "The Pragmatic Programmer",17.99, "pragmatic_programmer.jpg",  programming);
                save(bookRepository, "Refactoring",             21.99, "refactoring.jpg",           programming);
                save(bookRepository, "Domain-Driven Design",    24.99, "ddd.jpg",                   architecture);
                save(bookRepository, "Spring Boot in Action",   18.99, "spring_boot.jpg",           java);
                save(bookRepository, "Java Concurrency",        22.99, "java_concurrency.jpg",      java);
                save(bookRepository, "Microservices Patterns",  20.99, "microservices.jpg",         architecture);
            }
        };
    }

    private void save(BookRepository repo, String title, double price, String image, Category category) {
        Book b = new Book();
        b.setTitle(title);
        b.setPrice(price);
        b.setImageName(image);
        b.setCategory(category);
        repo.save(b);
    }
}
