package com.example.Bai5.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.List;
import com.example.Bai5.repository.ProductRepository;
import com.example.Bai5.model.Product;

@Service
public class ProductService {

    private static final int PAGE_SIZE = 5;

    @Autowired
    private ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Page<Product> getAllProductsPageable(int page) {
        Pageable pageable = PageRequest.of(page - 1, PAGE_SIZE);
        return productRepository.findAll(pageable);
    }

    public Page<Product> getAllProductsPageableWithSort(int page, String sort) {
        Pageable pageable;
        if (sort != null && !sort.isEmpty()) {
            if (sort.equals("price_asc")) {
                pageable = PageRequest.of(page - 1, PAGE_SIZE, Sort.by("price").ascending());
            } else if (sort.equals("price_desc")) {
                pageable = PageRequest.of(page - 1, PAGE_SIZE, Sort.by("price").descending());
            } else {
                pageable = PageRequest.of(page - 1, PAGE_SIZE);
            }
        } else {
            pageable = PageRequest.of(page - 1, PAGE_SIZE);
        }
        return productRepository.findAll(pageable);
    }

    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllProducts();
        }
        return productRepository.findByNameContainingIgnoreCase(keyword);
    }

    public Page<Product> searchProductsPageable(String keyword, int page) {
        Pageable pageable = PageRequest.of(page - 1, PAGE_SIZE);
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllProductsPageable(page);
        }
        return productRepository.findByNameContainingIgnoreCase(keyword, pageable);
    }

    public Page<Product> searchProductsPageableWithSort(String keyword, int page, String sort) {
        Pageable pageable;
        if (sort != null && !sort.isEmpty()) {
            if (sort.equals("price_asc")) {
                pageable = PageRequest.of(page - 1, PAGE_SIZE, Sort.by("price").ascending());
            } else if (sort.equals("price_desc")) {
                pageable = PageRequest.of(page - 1, PAGE_SIZE, Sort.by("price").descending());
            } else {
                pageable = PageRequest.of(page - 1, PAGE_SIZE);
            }
        } else {
            pageable = PageRequest.of(page - 1, PAGE_SIZE);
        }
        if (keyword == null || keyword.trim().isEmpty()) {
            return productRepository.findAll(pageable);
        }
        return productRepository.findByNameContainingIgnoreCase(keyword, pageable);
    }

    public Page<Product> filterByCategoryPageableWithSort(Integer categoryId, int page, String sort) {
        Pageable pageable;
        if (sort != null && !sort.isEmpty()) {
            if (sort.equals("price_asc")) {
                pageable = PageRequest.of(page - 1, PAGE_SIZE, Sort.by("price").ascending());
            } else if (sort.equals("price_desc")) {
                pageable = PageRequest.of(page - 1, PAGE_SIZE, Sort.by("price").descending());
            } else {
                pageable = PageRequest.of(page - 1, PAGE_SIZE);
            }
        } else {
            pageable = PageRequest.of(page - 1, PAGE_SIZE);
        }
        return productRepository.findByCategoryId(categoryId, pageable);
    }

    public Page<Product> filterByCategoryAndSearchPageableWithSort(Integer categoryId, String keyword, int page, String sort) {
        Pageable pageable;
        if (sort != null && !sort.isEmpty()) {
            if (sort.equals("price_asc")) {
                pageable = PageRequest.of(page - 1, PAGE_SIZE, Sort.by("price").ascending());
            } else if (sort.equals("price_desc")) {
                pageable = PageRequest.of(page - 1, PAGE_SIZE, Sort.by("price").descending());
            } else {
                pageable = PageRequest.of(page - 1, PAGE_SIZE);
            }
        } else {
            pageable = PageRequest.of(page - 1, PAGE_SIZE);
        }
        if (keyword == null || keyword.trim().isEmpty()) {
            return productRepository.findByCategoryId(categoryId, pageable);
        }
        return productRepository.findByCategoryIdAndNameContainingIgnoreCase(categoryId, keyword, pageable);
    }

    public void saveProduct(Product product) {
        productRepository.save(product);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}