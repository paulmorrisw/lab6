package com.elkabani.mydb.controllers;

import com.elkabani.mydb.dtos.ProductDto;
import com.elkabani.mydb.entities.Category;
import com.elkabani.mydb.entities.Product;
import com.elkabani.mydb.mappers.ProductMapper;
import com.elkabani.mydb.repositories.CategoryRepository;
import com.elkabani.mydb.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    // GET /products  (optional: ?categoryId=1)
    @GetMapping
    public List<ProductDto> listProducts(@RequestParam(name = "categoryId", required = false) Long categoryId) {
        List<Product> found;
        if (categoryId == null) {
            found = productRepository.findAll();
        } else {
            found = productRepository.findByCategoryId(categoryId);
        }

        List<ProductDto> result = new ArrayList<>();
        for (Product product : found) {
            result.add(productMapper.toDto(product));
        }
        return result;
    }

    // GET /products/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            return ResponseEntity.notFound().build();          // 404
        }
        return ResponseEntity.ok(productMapper.toDto(product)); // 200
    }

    // POST /products
    @PostMapping
    public ResponseEntity<ProductDto> addProduct(@RequestBody ProductDto request) {
        Category category = findCategory(request.getCategoryId());
        if (category == null) {
            return ResponseEntity.badRequest().build();         // 400
        }

        Product newProduct = productMapper.toEntity(request);
        newProduct.setCategory(category);
        Product saved = productRepository.save(newProduct);

        return ResponseEntity.status(HttpStatus.CREATED).body(productMapper.toDto(saved)); // 201
    }

    // PUT /products/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> editProduct(@PathVariable Long id, @RequestBody ProductDto request) {
        Product existing = productRepository.findById(id).orElse(null);
        if (existing == null) {
            return ResponseEntity.notFound().build();           // 404
        }

        Category category = findCategory(request.getCategoryId());
        if (category == null) {
            return ResponseEntity.badRequest().build();         // 400
        }

        productMapper.update(request, existing);
        existing.setCategory(category);
        Product saved = productRepository.save(existing);

        return ResponseEntity.ok(productMapper.toDto(saved));   // 200
    }

    // DELETE /products/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeProduct(@PathVariable Long id) {
        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();           // 404
        }
        productRepository.deleteById(id);
        return ResponseEntity.noContent().build();              // 204
    }

    // Returns the category with this id, or null if the id is missing or doesn't exist
    private Category findCategory(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        return categoryRepository.findById(categoryId).orElse(null);
    }
}