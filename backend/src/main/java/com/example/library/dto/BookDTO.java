
package com.example.library.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BookDTO {

    private Long id;

    @NotBlank(message = "ISBN不能为空")
    private String isbn;

    @NotBlank(message = "书名不能为空")
    private String title;

    @NotBlank(message = "作者不能为空")
    private String author;

    private String publisher;

    private String publishDate;

    private Long categoryId;

    private Integer quantity;

    private BigDecimal price;

    private String description;

    private Integer status;
}
