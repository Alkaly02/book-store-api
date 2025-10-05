package org.niit.book_tracker.response;

import lombok.*;

@Setter
@Getter
@Data
public class ApiResponse<T> {
    private String message;
    private T data;

    public ApiResponse(String message, T data) {
        this.message = message;
        this.data = data;
    }

}
