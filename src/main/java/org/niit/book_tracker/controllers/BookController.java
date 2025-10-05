package org.niit.book_tracker.controllers;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.niit.book_tracker.dto.book.BookDto;
import org.niit.book_tracker.exception.CustomException;
import org.niit.book_tracker.models.Book;
import org.niit.book_tracker.models.Role;
import org.niit.book_tracker.models.User;
import org.niit.book_tracker.repository.BookRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/books")
@RequiredArgsConstructor
public class BookController {
    private final BookRepository bookRepository;
    private final ModelMapper modelMapper;

    @GetMapping("")
    public List<BookDto> getAll() {
        return bookRepository.findAll().stream().map(this::convertToBookDto).toList();
    }

    @PostMapping("")
    public BookDto addBook(@RequestBody Book book, @AuthenticationPrincipal User user) {
        book.setAddedBy(user);
        return this.convertToBookDto(bookRepository.save(book));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookDto> getBookById(@PathVariable Long id) {
        return bookRepository.findById(id)
                .map(this::convertToBookDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookDto> updateBook(@PathVariable Long id, @RequestBody Book
            book, @AuthenticationPrincipal User user) {
        BookDto book1 = bookRepository.findById(id)
                .map(existingBook -> {
                    if (!existingBook.getAddedBy().getId().equals(user.getId()) &&
                            !user.getRole().equals(Role.valueOf("ADMIN"))) {
                        throw new CustomException("Vous n'avez pas les permissions necessaire");
                    }
                    book.setId(id);
                    book.setAddedBy(user);
                    return bookRepository.save(book);
                })
                .map(this::convertToBookDto)
                .orElseThrow(() -> new CustomException("Livre introuvable"));
        return ResponseEntity.ok(book1);
    }

    @DeleteMapping("/{id}")
    public void deleteBook(@PathVariable Long id,
                                           @AuthenticationPrincipal User user) {
        bookRepository.findById(id)
                .map(book -> {
                    if (!book.getAddedBy().getId().equals(user.getId()) &&
                            !user.getRole().equals(Role.valueOf("ADMIN"))) {
                        throw new CustomException("Vous n'avez pas les permissions necessaire");
                    }
                    bookRepository.deleteById(id);
                    return ResponseEntity.ok().build();
                })
                .orElseThrow(() -> new CustomException("Livre introuvable"));
    }

//    @GetMapping("/search")
//    public List<Book> searchBooks(@RequestParam String query) {
//        return bookRepository.findByTitleContainingOrAuthorContaining(query, query);
//    }

    private BookDto convertToBookDto(Book book){
        return modelMapper.map(book, BookDto.class);
    }
}
