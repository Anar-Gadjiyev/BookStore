package com.bookstore.service;

import com.bookstore.model.Book;
import com.bookstore.repository.BookRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository repo;

    public BookService(BookRepository repo) {
        this.repo = repo;
    }

    // Week 10: Cache method result; evicted when a book is saved or deleted
    @Cacheable("books")
    public List<Book> getAll() {
        return repo.findAll();
    }

    @CacheEvict(value = "books", allEntries = true)
    public void save(Book b) {
        repo.save(b);
    }

    @CacheEvict(value = "books", allEntries = true)
    public void delete(Long id) {
        repo.deleteById(id);
    }

    public Book findById(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Book not found: " + id));
    }
}
