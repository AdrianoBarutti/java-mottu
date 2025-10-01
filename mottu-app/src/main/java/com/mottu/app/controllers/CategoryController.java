package com.mottu.app.controllers;

import com.mottu.app.dtos.requests.CategoryRequest;
import com.mottu.app.dtos.responses.CategoryResponse;
import com.mottu.app.entities.Category;
import com.mottu.app.exceptions.ResourceDatabaseException;
import com.mottu.app.exceptions.ResourceExistsException;
import com.mottu.app.exceptions.ResourceNotFoundException;
import com.mottu.app.services.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador para gerenciar categorias usando Thymeleaf.
 */
@Controller
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/list")
    public String listCategories(Model model) throws ResourceDatabaseException {
        List<CategoryResponse> categories = categoryService.readAllCategories();
        model.addAttribute("categories", categories);
        return "category/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("categoryRequest", new CategoryRequest());
        return "category/create";
    }

    @PostMapping("/create")
    public String createCategory(@ModelAttribute CategoryRequest categoryRequest, Model model) throws ResourceExistsException, ResourceDatabaseException {
        categoryService.createCategory(categoryRequest);
        return "redirect:/category";
    }

    @PostMapping("/edit/{id}")
    public String updateCategory(@PathVariable Long id, @ModelAttribute CategoryRequest categoryRequest) throws ResourceExistsException, ResourceDatabaseException {
        categoryService.updateCategory(id, categoryRequest);
        return "redirect:/category";
    }

    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable long id) throws ResourceExistsException, ResourceDatabaseException {
        categoryService.deleteCategory(id);
        return "redirect:/category";
    }

    @GetMapping("/{id:\\d+}")
    public String findCategoryById(@PathVariable long id, Model model) throws ResourceNotFoundException {
        CategoryResponse category = categoryService.findCategoryById(id);
        model.addAttribute("category", category);
        return "category/detail";
    }

    @GetMapping("/name/{name}")
    public String findCategoryByName(@PathVariable String name, Model model) throws ResourceNotFoundException {
        Category category = categoryService.findCategoryByName(name);
        model.addAttribute("category", category);
        return "category/detail";
    }
}
