package com.faiz.ItSupport.Controller;

import com.faiz.ItSupport.DTO.CategoryResponse;
import com.faiz.ItSupport.Service.CategoryService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) { this.categoryService = categoryService; }

    @GetMapping
    public List<CategoryResponse> list() { return categoryService.list(); }
}