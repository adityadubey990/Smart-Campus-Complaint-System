package com.lnct.campus.service;

import com.lnct.campus.dto.CategoryRequest;
import com.lnct.campus.entity.Category;
import com.lnct.campus.exception.DuplicateResourceException;
import com.lnct.campus.exception.ResourceNotFoundException;
import com.lnct.campus.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Autowired
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id " + id));
    }

    public Category create(CategoryRequest req) {
        if (categoryRepository.existsByNameIgnoreCase(req.name().trim())) {
            throw new DuplicateResourceException("Category already exists: " + req.name());
        }
        return categoryRepository.save(new Category(req.name().trim(), req.description()));
    }
}
