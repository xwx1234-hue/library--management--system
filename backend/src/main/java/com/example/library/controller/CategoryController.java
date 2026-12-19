
package com.example.library.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.dto.CategoryDTO;
import com.example.library.dto.ResponseDTO;
import com.example.library.entity.Category;
import com.example.library.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseDTO<Page<Category>> list(@RequestParam(defaultValue = "1") Integer page,
                                             @RequestParam(defaultValue = "10") Integer size,
                                             @RequestParam(required = false) String name) {
        Page<Category> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            queryWrapper.like(Category::getName, name);
        }
        queryWrapper.orderByDesc(Category::getCreatedAt);
        return ResponseDTO.success(categoryService.page(pageParam, queryWrapper));
    }

    @GetMapping("/all")
    public ResponseDTO<java.util.List<Category>> getAll() {
        return ResponseDTO.success(categoryService.list());
    }

    @GetMapping("/{id}")
    public ResponseDTO<Category> getById(@PathVariable Long id) {
        return ResponseDTO.success(categoryService.getById(id));
    }

    @PostMapping
    public ResponseDTO<Category> create(@Valid @RequestBody CategoryDTO categoryDTO) {
        Category category = new Category();
        category.setName(categoryDTO.getName());
        category.setDescription(categoryDTO.getDescription());
        category.setStatus(categoryDTO.getStatus());
        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());
        categoryService.save(category);
        return ResponseDTO.success("创建成功", category);
    }

    @PutMapping("/{id}")
    public ResponseDTO<Category> update(@PathVariable Long id, @RequestBody CategoryDTO categoryDTO) {
        Category category = categoryService.getById(id);
        if (category == null) {
            return ResponseDTO.error(404, "分类不存在");
        }
        if (categoryDTO.getName() != null) category.setName(categoryDTO.getName());
        if (categoryDTO.getDescription() != null) category.setDescription(categoryDTO.getDescription());
        if (categoryDTO.getStatus() != null) category.setStatus(categoryDTO.getStatus());
        category.setUpdatedAt(LocalDateTime.now());
        categoryService.updateById(category);
        return ResponseDTO.success("更新成功", category);
    }

    @DeleteMapping("/{id}")
    public ResponseDTO<Void> delete(@PathVariable Long id) {
        categoryService.removeById(id);
        return ResponseDTO.success("删除成功", null);
    }
}
