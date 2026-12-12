package com.faiz.ItSupport.Service;

import com.faiz.ItSupport.DTO.CategoryRequest;
import com.faiz.ItSupport.DTO.CategoryResponse;
import com.faiz.ItSupport.Entity.Category;
import com.faiz.ItSupport.Exception.BadRequestException;
import com.faiz.ItSupport.Repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryResponse> list() {
        return categoryRepository.findAll().stream()
                .map(c -> new CategoryResponse(c.getId(), c.getName())).toList();
    }

    public CategoryResponse create(CategoryRequest req) {
        if (categoryRepository.existsByNameIgnoreCase(req.name().trim())) {
            throw new BadRequestException("Category already exists");
        }
        Category c = categoryRepository.save(new Category(req.name().trim()));
        return new CategoryResponse(c.getId(), c.getName());
    }
}