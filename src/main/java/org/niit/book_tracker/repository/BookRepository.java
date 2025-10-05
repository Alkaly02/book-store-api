package org.niit.book_tracker.repository;

import org.niit.book_tracker.models.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {
}
