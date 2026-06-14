package com.bookstore.controller;

import com.bookstore.async.BookNotificationService;
import com.bookstore.model.Book;
import com.bookstore.service.BookService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Controller
public class BookController {

    private final BookService service;
    private final BookNotificationService notificationService;

    private static final String IMAGE_DIR = "src/main/resources/static/images/";

    public BookController(BookService service, BookNotificationService notificationService) {
        this.service = service;
        this.notificationService = notificationService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("books", service.getAll());
        return "index";
    }

    @GetMapping("/books/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Book book = service.getAll().stream()
                .filter(b -> b.getId().equals(id))
                .findFirst()
                .orElse(null);
        if (book == null) return "redirect:/";
        model.addAttribute("book", book);
        return "book-detail";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("book", new Book());
        return "add-book";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Book book,
                       BindingResult result,
                       @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
        if (result.hasErrors()) return "add-book";

        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                Path uploadDir = Paths.get(IMAGE_DIR);
                Files.createDirectories(uploadDir);
                String originalName = imageFile.getOriginalFilename();
                String ext = (originalName != null && originalName.contains("."))
                        ? originalName.substring(originalName.lastIndexOf("."))
                        : ".jpg";
                String fileName = UUID.randomUUID().toString() + ext;
                imageFile.transferTo(uploadDir.resolve(fileName).toFile());
                book.setImageName(fileName);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        service.save(book);
        notificationService.notifyBookAdded(book.getTitle());
        return "redirect:/";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/";
    }
}
