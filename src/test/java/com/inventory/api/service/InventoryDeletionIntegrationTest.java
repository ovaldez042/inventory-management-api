package com.inventory.api.service;

import com.inventory.api.dto.CategoryRequest;
import com.inventory.api.dto.CategoryResponse;
import com.inventory.api.dto.ProductRequest;
import com.inventory.api.dto.ProductResponse;
import com.inventory.api.repository.CategoryRepository;
import com.inventory.api.repository.ProductRepository;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Testcontainers
@Transactional
class InventoryDeletionIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void shouldDeleteExistingProduct() {

        CategoryResponse category = createCategory();
        ProductResponse product = createProduct(category.id());

        productService.delete(product.id());
        productRepository.flush();

        assertThat(productRepository.existsById(product.id()))
                .isFalse();

        assertThat(categoryRepository.existsById(category.id()))
                .isTrue();
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingProduct() {

        assertThatThrownBy(() -> productService.delete(-1L))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException error =
                            (ResponseStatusException) ex;

                    assertThat(error.getStatusCode())
                            .isEqualTo(HttpStatus.NOT_FOUND);
                });
    }

    @Test
    void shouldDeleteEmptyCategory() {

        CategoryResponse category = createCategory();

        categoryService.delete(category.id());
        categoryRepository.flush();

        assertThat(categoryRepository.existsById(category.id()))
                .isFalse();
    }

    @Test
    void shouldRejectDeletingCategoryWithProducts() {

        CategoryResponse category = createCategory();
        ProductResponse product = createProduct(category.id());

        assertThatThrownBy(() -> categoryService.delete(category.id()))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException error =
                            (ResponseStatusException) ex;

                    assertThat(error.getStatusCode())
                            .isEqualTo(HttpStatus.CONFLICT);
                });

        assertThat(categoryRepository.existsById(category.id()))
                .isTrue();

        assertThat(productRepository.existsById(product.id()))
                .isTrue();
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingCategory() {

        assertThatThrownBy(() -> categoryService.delete(-1L))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException error =
                            (ResponseStatusException) ex;

                    assertThat(error.getStatusCode())
                            .isEqualTo(HttpStatus.NOT_FOUND);
                });
    }

    @Test
    void shouldReturnNotFoundWhenFindingMissingProduct() {

        assertThatThrownBy(() -> productService.findById(-1L))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException error =
                            (ResponseStatusException) ex;

                    assertThat(error.getStatusCode())
                            .isEqualTo(HttpStatus.NOT_FOUND);
                });
    }

    @Test
    void shouldReturnNotFoundWhenFindingMissingCategory() {

        assertThatThrownBy(() -> categoryService.findById(-1L))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException error =
                            (ResponseStatusException) ex;

                    assertThat(error.getStatusCode())
                            .isEqualTo(HttpStatus.NOT_FOUND);
                });
    }

    @Test
    void shouldRejectProductWithMissingCategory() {

        ProductRequest request = new ProductRequest(
                "Teclado",
                "TEC-001",
                new BigDecimal("25.50"),
                10,
                -1L
        );

        assertThatThrownBy(() -> productService.create(request))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException error =
                            (ResponseStatusException) ex;

                    assertThat(error.getStatusCode())
                            .isEqualTo(HttpStatus.NOT_FOUND);
                });
    }

    private CategoryResponse createCategory() {

        return categoryService.create(
                new CategoryRequest(
                        "Categoria de prueba",
                        "Descripcion de prueba"
                )
        );
    }

    private ProductResponse createProduct(Long categoryId) {

        return productService.create(
                new ProductRequest(
                        "Producto de prueba",
                        "TEST-001",
                        new BigDecimal("10.00"),
                        5,
                        categoryId
                )
        );
    }
}
