package com.example.Bai5.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import com.example.Bai5.service.ProductService;
import com.example.Bai5.service.CategoryService;
import com.example.Bai5.model.Product;
import com.example.Bai5.model.Category;

@Controller
@RequestMapping({"/products", "/product"})
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public String listProducts(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "sort", required = false) String sort,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            Model model) {
        Page<Product> productPage;
        
        // If category is selected
        if (categoryId != null && categoryId > 0) {
            if (keyword != null && !keyword.trim().isEmpty()) {
                productPage = productService.filterByCategoryAndSearchPageableWithSort(categoryId, keyword, page, sort);
                model.addAttribute("keyword", keyword);
            } else {
                productPage = productService.filterByCategoryPageableWithSort(categoryId, page, sort);
            }
            model.addAttribute("selectedCategoryId", categoryId);
        } else {
            // No category selected - show all
            if (keyword != null && !keyword.trim().isEmpty()) {
                productPage = productService.searchProductsPageableWithSort(keyword, page, sort);
                model.addAttribute("keyword", keyword);
            } else {
                productPage = productService.getAllProductsPageableWithSort(page, sort);
            }
        }
        
        model.addAttribute("products", productPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());
        model.addAttribute("hasNext", productPage.hasNext());
        model.addAttribute("hasPrevious", productPage.hasPrevious());
        model.addAttribute("currentSort", sort);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "product/list";
    }

    @GetMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String showAddForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "product/add";
    }

    @PostMapping("/save")
    @PreAuthorize("hasRole('ADMIN')")
    public String saveProduct(@ModelAttribute("product") Product product) {
        productService.saveProduct(product);
        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("product", productService.getProductById(id));
        model.addAttribute("categories", categoryService.getAllCategories());
        return "product/edit";
    }

    @PostMapping("/update")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateProduct(@ModelAttribute("product") Product product) {
        if (product.getCategory() != null) {
            Category category = categoryService.getCategoryById(product.getCategory().getId());
            product.setCategory(category);
        }
        productService.saveProduct(product);
        return "redirect:/products";
    }

    @GetMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteProduct(@PathVariable("id") Long id) {
        productService.deleteProduct(id);
        return "redirect:/products";
    }
}
