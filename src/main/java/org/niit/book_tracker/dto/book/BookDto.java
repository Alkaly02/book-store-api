package org.niit.book_tracker.dto.book;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.niit.book_tracker.dto.user.UserDto;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookDto {
    private Long id;
    private String title;
    private String author;
    private String isbn;
    private int year;
    private String genre;
    private String description;
    private String imageUrl;
    private UserDto addedBy;
}
