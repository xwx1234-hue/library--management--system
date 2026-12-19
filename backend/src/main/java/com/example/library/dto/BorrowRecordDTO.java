
package com.example.library.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BorrowRecordDTO {

    private Long id;

    private Long userId;

    private Long bookId;

    private LocalDateTime borrowDate;

    private LocalDateTime dueDate;

    private LocalDateTime returnDate;

    private Integer status;
}
