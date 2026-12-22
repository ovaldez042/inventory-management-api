package com.inventory.api.service;

import com.inventory.api.dto.CategoryResponse;
import com.inventory.api.dto.ProductRequest;
import com.inventory.api.dto.ProductResponse;
import com.inventory.api.entity.Category;
import com.inventory.api.entity.Product;
import com.inventory.api.repository.CategoryRepository;
import com.inventory.api.repository.ProductRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public ProductResponse create(ProductRequest request) {
        String sku = request.sku().trim();

        if (productRepository.existsBySku(sku)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un producto con ese SKU"
            );
        }

        Category category = getCategory(request.categoryId());

        Product product = new Product(
                request.name().trim(),
                sku,
                request.price(),
                request.stock(),
                category
        );

        return toResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return toResponse(getProduct(id));
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> findByCategory(
            Long categoryId, Pageable pageable) {

        getCategory(categoryId);

        return productRepository.findByCategoryId(
                categoryId, pageable
        ).map(this::toResponse);
    }

    public ProductResponse update(Long id, ProductRequest request) {
        Product product = getProduct(id);
        String sku = request.sku().trim();

        if (!product.getSku().equals(sku)
                && productRepository.existsBySku(sku)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un producto con ese SKU"
            );
        }

        Category category = getCategory(request.categoryId());

        product.setName(request.name().trim());
        product.setSku(sku);
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setCategory(category);

        return toResponse(productRepository.save(product));
    }

    public void delete(Long id) {
        productRepository.delete(getProduct(id));
    }

    private Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Producto no encontrado"
                ));
    }

    private Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Categoria no encontrada"
                ));
    }

    private ProductResponse toResponse(Product product) {
        Category category = product.getCategory();

        CategoryResponse categoryResponse = new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getPrice(),
                product.getStock(),
                categoryResponse,
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}