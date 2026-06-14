package com.bookstore.async;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class BookNotificationService {

    private static final Logger log = LoggerFactory.getLogger(BookNotificationService.class);

    /**
     * Week 12 (option A): Async method – simulates sending an email notification
     * when a new book is saved. Runs in a separate thread pool thread.
     */
    @Async
    public void notifyBookAdded(String title) {
        log.info("[ASYNC] Sending notification for new book: '{}' (thread: {})",
                title, Thread.currentThread().getName());
        try {
            Thread.sleep(1000); // simulate I/O delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.info("[ASYNC] Notification sent for book: '{}'", title);
    }
}
