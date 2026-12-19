package com.example.library;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // 放行全部请求，无需登录
        http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        // 关闭CSRF防护，避免前端POST请求拦截
        http.csrf(csrf -> csrf.disable());
        return http.build();
    }
}