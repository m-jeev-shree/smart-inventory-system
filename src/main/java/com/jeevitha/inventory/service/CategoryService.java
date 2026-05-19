package com.jeevitha.inventory.service;

import com.jeevitha.inventory.config.GlobalExceptionHandler.BusinessException;
import com.jeevitha.inventory.config.GlobalExceptionHandler.ResourceNotFoundException;
import com.jeevitha.inventory.model.Category;
import com.jeevitha.inventory.repository.CategoryRepository;
import com.jeevitha.inventory.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * CategoryService — business logic for category management.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with ID: " + id));
    }

    public Category createCategory(Category category) {
        if (categoryRepository.existsByNameIgnoreCase(category.getName())) {
            throw new BusinessException(
                    "Category '" + category.getName() + "' already exists.");
        }
        return categoryRepository.save(category);
    }

    public Category updateCategory(Long id, Category updated) {
        Category existing = getCategoryById(id);

        // Check name uniqueness only if it changed
        if (!existing.getName().equalsIgnoreCase(updated.getName()) &&
                categoryRepository.existsByNameIgnoreCase(updated.getName())) {
            throw new BusinessException(
                    "Category '" + updated.getName() + "' already exists.");
        }

        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        return categoryRepository.save(existing);
    }

    public void deleteCategory(Long id) {
        Category category = getCategoryById(id);

        // Business rule: cannot delete a category that still has products assigned
        long productCount = productRepository.countByCategoryId(id);
        if (productCount > 0) {
            throw new BusinessException(
                    "Cannot delete category '" + category.getName() +
                    "'. It has " + productCount + " product(s) assigned. " +
                    "Reassign or delete those products first.");
        }

        categoryRepository.delete(category);
    }
}
