
package com.example.library.controller;

import com.example.library.dto.LoginDTO;
import com.example.library.dto.ResponseDTO;
import com.example.library.entity.User;
import com.example.library.service.UserService;
import com.example.library.util.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil, 
                          UserService userService, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseDTO<Map<String, Object>> login(@Valid @RequestBody LoginDTO loginDTO) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        User user = userService.findByUsername(loginDTO.getUsername());
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        
        return ResponseDTO.success(result);
    }

    @PostMapping("/register")
    public ResponseDTO<User> register(@Valid @RequestBody LoginDTO loginDTO) {
        if (userService.findByUsername(loginDTO.getUsername()) != null) {
            return ResponseDTO.error(400, "用户名已存在");
        }
        
        User user = new User();
        user.setUsername(loginDTO.getUsername());
        user.setPassword(passwordEncoder.encode(loginDTO.getPassword()));
        user.setRole(2);
        user.setStatus(1);
        
        userService.save(user);
        return ResponseDTO.success("注册成功", user);
    }
}
