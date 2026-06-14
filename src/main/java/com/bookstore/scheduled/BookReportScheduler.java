package com.bookstore.scheduled;

import com.bookstore.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BookReportScheduler {

    private static final Logger log = LoggerFactory.getLogger(BookReportScheduler.class);
    private final BookRepository bookRepository;

    public BookReportScheduler(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    /**
     * Week 12 (option B): Scheduled task – logs total book count every 60 seconds.
     */
    @Scheduled(fixedDelay = 60_000)
    public void reportBookCount() {
        long count = bookRepository.count();
        log.info("[SCHEDULER] Total books in store: {}", count);
    }
}
