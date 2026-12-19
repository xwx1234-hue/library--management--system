
package com.example.library.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.dto.BorrowRecordDTO;
import com.example.library.dto.ResponseDTO;
import com.example.library.entity.Book;
import com.example.library.entity.BorrowRecord;
import com.example.library.entity.User;
import com.example.library.service.BookService;
import com.example.library.service.BorrowRecordService;
import com.example.library.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/borrows")
public class BorrowRecordController {

    private final BorrowRecordService borrowRecordService;
    private final BookService bookService;
    private final UserService userService;

    public BorrowRecordController(BorrowRecordService borrowRecordService, 
                                   BookService bookService, UserService userService) {
        this.borrowRecordService = borrowRecordService;
        this.bookService = bookService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseDTO<Page<BorrowRecord>> list(@RequestParam(defaultValue = "1") Integer page,
                                                 @RequestParam(defaultValue = "10") Integer size,
                                                 @RequestParam(required = false) Long userId,
                                                 @RequestParam(required = false) Integer status) {
        Page<BorrowRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<BorrowRecord> queryWrapper = new LambdaQueryWrapper<>();
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String authority = auth.getAuthorities().iterator().next().getAuthority();
        
        if (!"1".equals(authority)) {
            User currentUser = userService.findByUsername(auth.getName());
            queryWrapper.eq(BorrowRecord::getUserId, currentUser.getId());
        } else if (userId != null) {
            queryWrapper.eq(BorrowRecord::getUserId, userId);
        }
        
        if (status != null) {
            queryWrapper.eq(BorrowRecord::getStatus, status);
        }
        queryWrapper.orderByDesc(BorrowRecord::getCreatedAt);
        return ResponseDTO.success(borrowRecordService.page(pageParam, queryWrapper));
    }

    @GetMapping("/{id}")
    public ResponseDTO<BorrowRecord> getById(@PathVariable Long id) {
        return ResponseDTO.success(borrowRecordService.getById(id));
    }

    @PostMapping
    public ResponseDTO<BorrowRecord> borrow(@RequestBody BorrowRecordDTO borrowRecordDTO) {
        Book book = bookService.getById(borrowRecordDTO.getBookId());
        if (book == null) {
            return ResponseDTO.error(404, "图书不存在");
        }
        if (book.getAvailableQuantity() <= 0) {
            return ResponseDTO.error(400, "图书库存不足");
        }

        User user = userService.getById(borrowRecordDTO.getUserId());
        if (user == null) {
            return ResponseDTO.error(404, "用户不存在");
        }

        BorrowRecord record = new BorrowRecord();
        record.setUserId(borrowRecordDTO.getUserId());
        record.setBookId(borrowRecordDTO.getBookId());
        record.setBorrowDate(LocalDateTime.now());
        record.setDueDate(LocalDateTime.now().plusDays(30));
        record.setStatus(0);
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        borrowRecordService.save(record);

        book.setAvailableQuantity(book.getAvailableQuantity() - 1);
        bookService.updateById(book);

        return ResponseDTO.success("借阅成功", record);
    }

    @PutMapping("/{id}/return")
    public ResponseDTO<BorrowRecord> returnBook(@PathVariable Long id) {
        BorrowRecord record = borrowRecordService.getById(id);
        if (record == null) {
            return ResponseDTO.error(404, "借阅记录不存在");
        }
        if (record.getStatus() == 1) {
            return ResponseDTO.error(400, "图书已归还");
        }

        record.setReturnDate(LocalDateTime.now());
        record.setStatus(1);
        record.setUpdatedAt(LocalDateTime.now());
        borrowRecordService.updateById(record);

        Book book = bookService.getById(record.getBookId());
        book.setAvailableQuantity(book.getAvailableQuantity() + 1);
        bookService.updateById(book);

        return ResponseDTO.success("归还成功", record);
    }

    @DeleteMapping("/{id}")
    public ResponseDTO<Void> delete(@PathVariable Long id) {
        BorrowRecord record = borrowRecordService.getById(id);
        if (record == null) {
            return ResponseDTO.error(404, "借阅记录不存在");
        }
        if (record.getStatus() == 0) {
            Book book = bookService.getById(record.getBookId());
            if (book != null) {
                book.setAvailableQuantity(book.getAvailableQuantity() + 1);
                bookService.updateById(book);
            }
        }
        borrowRecordService.removeById(id);
        return ResponseDTO.success("删除成功", null);
    }
}
