
package com.example.library.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.dto.BookDTO;
import com.example.library.dto.ResponseDTO;
import com.example.library.entity.Book;
import com.example.library.entity.BorrowRecord;
import com.example.library.service.BookService;
import com.example.library.service.BorrowRecordService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;
    private final BorrowRecordService borrowRecordService;

    public BookController(BookService bookService, BorrowRecordService borrowRecordService) {
        this.bookService = bookService;
        this.borrowRecordService = borrowRecordService;
    }

    @GetMapping
    public ResponseDTO<Page<Book>> list(@RequestParam(defaultValue = "1") Integer page,
                                         @RequestParam(defaultValue = "10") Integer size,
                                         @RequestParam(required = false) String title,
                                         @RequestParam(required = false) Long categoryId) {
        Page<Book> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Book> queryWrapper = new LambdaQueryWrapper<>();
        if (title != null && !title.isEmpty()) {
            queryWrapper.like(Book::getTitle, title);
        }
        if (categoryId != null) {
            queryWrapper.eq(Book::getCategoryId, categoryId);
        }
        queryWrapper.orderByDesc(Book::getCreatedAt);
        return ResponseDTO.success(bookService.page(pageParam, queryWrapper));
    }

    @GetMapping("/all")
    public ResponseDTO<List<Book>> getAll() {
        return ResponseDTO.success(bookService.list());
    }

    @GetMapping("/{id}")
    public ResponseDTO<Book> getById(@PathVariable Long id) {
        return ResponseDTO.success(bookService.getById(id));
    }

    @PostMapping
    public ResponseDTO<Book> create(@Valid @RequestBody BookDTO bookDTO) {
        Book book = new Book();
        book.setIsbn(bookDTO.getIsbn());
        book.setTitle(bookDTO.getTitle());
        book.setAuthor(bookDTO.getAuthor());
        book.setPublisher(bookDTO.getPublisher());
        book.setPublishDate(bookDTO.getPublishDate());
        book.setCategoryId(bookDTO.getCategoryId());
        book.setQuantity(bookDTO.getQuantity());
        book.setAvailableQuantity(bookDTO.getQuantity());
        book.setPrice(bookDTO.getPrice());
        book.setDescription(bookDTO.getDescription());
        book.setStatus(bookDTO.getStatus());
        book.setCreatedAt(LocalDateTime.now());
        book.setUpdatedAt(LocalDateTime.now());
        bookService.save(book);
        return ResponseDTO.success("创建成功", book);
    }

    @PutMapping("/{id}")
    public ResponseDTO<Book> update(@PathVariable Long id, @RequestBody BookDTO bookDTO) {
        Book book = bookService.getById(id);
        if (book == null) {
            return ResponseDTO.error(404, "图书不存在");
        }
        if (bookDTO.getIsbn() != null) book.setIsbn(bookDTO.getIsbn());
        if (bookDTO.getTitle() != null) book.setTitle(bookDTO.getTitle());
        if (bookDTO.getAuthor() != null) book.setAuthor(bookDTO.getAuthor());
        if (bookDTO.getPublisher() != null) book.setPublisher(bookDTO.getPublisher());
        if (bookDTO.getPublishDate() != null) book.setPublishDate(bookDTO.getPublishDate());
        if (bookDTO.getCategoryId() != null) book.setCategoryId(bookDTO.getCategoryId());
        if (bookDTO.getQuantity() != null) {
            int diff = bookDTO.getQuantity() - book.getQuantity();
            book.setQuantity(bookDTO.getQuantity());
            book.setAvailableQuantity(book.getAvailableQuantity() + diff);
        }
        if (bookDTO.getPrice() != null) book.setPrice(bookDTO.getPrice());
        if (bookDTO.getDescription() != null) book.setDescription(bookDTO.getDescription());
        if (bookDTO.getStatus() != null) book.setStatus(bookDTO.getStatus());
        book.setUpdatedAt(LocalDateTime.now());
        bookService.updateById(book);
        return ResponseDTO.success("更新成功", book);
    }

    @DeleteMapping("/{id}")
    public ResponseDTO<Void> delete(@PathVariable Long id) {
        LambdaQueryWrapper<BorrowRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BorrowRecord::getBookId, id);
        queryWrapper.eq(BorrowRecord::getStatus, 0);
        long count = borrowRecordService.count(queryWrapper);
        if (count > 0) {
            return ResponseDTO.error(400, "该图书有未归还的借阅记录，无法删除");
        }
        bookService.removeById(id);
        return ResponseDTO.success("删除成功", null);
    }
}
