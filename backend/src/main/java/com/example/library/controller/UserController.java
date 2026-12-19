
package com.example.library.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.dto.ResponseDTO;
import com.example.library.dto.UserDTO;
import com.example.library.entity.User;
import com.example.library.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public ResponseDTO<Page<User>> list(@RequestParam(defaultValue = "1") Integer page,
                                         @RequestParam(defaultValue = "10") Integer size,
                                         @RequestParam(required = false) String username) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            queryWrapper.like(User::getUsername, username);
        }
        queryWrapper.orderByDesc(User::getCreatedAt);
        return ResponseDTO.success(userService.page(pageParam, queryWrapper));
    }

    @GetMapping("/{id}")
    public ResponseDTO<User> getById(@PathVariable Long id) {
        return ResponseDTO.success(userService.getById(id));
    }

    @PostMapping
    public ResponseDTO<User> create(@Valid @RequestBody UserDTO userDTO) {
        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setEmail(userDTO.getEmail());
        user.setPhone(userDTO.getPhone());
        user.setRealName(userDTO.getRealName());
        user.setRole(userDTO.getRole());
        user.setStatus(userDTO.getStatus());
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userService.save(user);
        return ResponseDTO.success("创建成功", user);
    }

    @PutMapping("/{id}")
    public ResponseDTO<User> update(@PathVariable Long id, @RequestBody UserDTO userDTO) {
        User user = userService.getById(id);
        if (user == null) {
            return ResponseDTO.error(404, "用户不存在");
        }
        if (userDTO.getUsername() != null) user.setUsername(userDTO.getUsername());
        if (userDTO.getPassword() != null && !userDTO.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        }
        if (userDTO.getEmail() != null) user.setEmail(userDTO.getEmail());
        if (userDTO.getPhone() != null) user.setPhone(userDTO.getPhone());
        if (userDTO.getRealName() != null) user.setRealName(userDTO.getRealName());
        if (userDTO.getRole() != null) user.setRole(userDTO.getRole());
        if (userDTO.getStatus() != null) user.setStatus(userDTO.getStatus());
        user.setUpdatedAt(LocalDateTime.now());
        userService.updateById(user);
        return ResponseDTO.success("更新成功", user);
    }

    @DeleteMapping("/{id}")
    public ResponseDTO<Void> delete(@PathVariable Long id) {
        userService.removeById(id);
        return ResponseDTO.success("删除成功", null);
    }
}
