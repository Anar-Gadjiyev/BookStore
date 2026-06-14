package com.bookstore.repository;

import com.bookstore.model.Book;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Test
    @DisplayName("Saved book can be retrieved by ID")
    void save_andFindById() {
        Book book = new Book();
        book.setTitle("Domain-Driven Design");
        book.setPrice(49.99);

        Book saved = bookRepository.save(book);

        Optional<Book> found = bookRepository.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Domain-Driven Design");
    }

    @Test
    @DisplayName("findAll returns all saved books")
    void findAll_returnsAllBooks() {
        Book b1 = new Book(); b1.setTitle("Book A"); b1.setPrice(10.0);
        Book b2 = new Book(); b2.setTitle("Book B"); b2.setPrice(20.0);
        bookRepository.save(b1);
        bookRepository.save(b2);

        List<Book> books = bookRepository.findAll();

        assertThat(books).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    @DisplayName("Deleted book is no longer retrievable")
    void delete_removesBook() {
        Book book = new Book();
        book.setTitle("To Be Deleted");
        book.setPrice(5.0);
        Book saved = bookRepository.save(book);

        bookRepository.deleteById(saved.getId());

        Optional<Book> found = bookRepository.findById(saved.getId());
        assertThat(found).isEmpty();
    }
}
