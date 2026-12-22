package com.inventory.api.controller;

import com.inventory.api.dto.CategoryRequest;
import com.inventory.api.dto.CategoryResponse;
import com.inventory.api.dto.ProductRequest;
import com.inventory.api.dto.ProductResponse;
import com.inventory.api.service.CategoryService;
import com.inventory.api.service.ProductService;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import org.junit.jupiter.api.BeforeEach;

import static org.springframework.security.test.web.servlet.setup
        .SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request
        .SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request
        .MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result
        .MockMvcResultMatchers.*;

@SpringBootTest
@Testcontainers
@Transactional
@WithMockUser
class InventoryControllerIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService productService;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void shouldCreateCategory() throws Exception {

        mvc.perform(post("/api/categories")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Electronica",
                        "description": "Equipos electronicos"
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Electronica"));
    }

    @Test
    void shouldListCategories() throws Exception {

        createCategory();

        mvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").isNumber());
    }

    @Test
    void shouldFindCategoryById() throws Exception {

        CategoryResponse category = createCategory();

        mvc.perform(get("/api/categories/{id}", category.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(category.id()))
                .andExpect(jsonPath("$.name").value("Categoria HTTP"));
    }

    @Test
    void shouldUpdateCategory() throws Exception {

        CategoryResponse category = createCategory();

        mvc.perform(put("/api/categories/{id}", category.id())
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Categoria actualizada",
                        "description": "Nueva descripcion"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name")
                        .value("Categoria actualizada"));
    }

    @Test
    void shouldDeleteEmptyCategory() throws Exception {

        CategoryResponse category = createCategory();

        mvc.perform(delete("/api/categories/{id}", category.id())
                .with(csrf()))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/categories/{id}", category.id()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectDeletingCategoryWithProducts() throws Exception {

        CategoryResponse category = createCategory();
        createProduct(category.id());

        mvc.perform(delete("/api/categories/{id}", category.id())
                .with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.path")
                        .value("/api/categories/" + category.id()));
    }

    @Test
    void shouldRejectInvalidCategory() throws Exception {

        mvc.perform(post("/api/categories")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "",
                        "description": "Categoria invalida"
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.name")
                        .exists());
    }

    @Test
    void shouldCreateProduct() throws Exception {

        CategoryResponse category = createCategory();

        String body = """
                {
                    "name": "Teclado",
                    "sku": "HTTP-001",
                    "price": 25.50,
                    "stock": 10,
                    "categoryId": %d
                }
                """.formatted(category.id());

        mvc.perform(post("/api/products")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Teclado"))
                .andExpect(jsonPath("$.sku").value("HTTP-001"))
                .andExpect(jsonPath("$.category.id")
                        .value(category.id()));
    }

    @Test
    void shouldListProducts() throws Exception {

        CategoryResponse category = createCategory();
        createProduct(category.id());

        mvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").isNumber());
    }

    @Test
    void shouldFilterProductsByCategory() throws Exception {

        CategoryResponse category = createCategory();
        ProductResponse product = createProduct(category.id());

        mvc.perform(get("/api/products")
                .param("categoryId", category.id().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id")
                        .value(product.id()))
                .andExpect(jsonPath("$.content[0].category.id")
                        .value(category.id()));
    }

    @Test
    void shouldUpdateProduct() throws Exception {

        CategoryResponse category = createCategory();
        ProductResponse product = createProduct(category.id());

        String body = """
                {
                    "name": "Monitor actualizado",
                    "sku": "HTTP-001",
                    "price": 150.00,
                    "stock": 20,
                    "categoryId": %d
                }
                """.formatted(category.id());

        mvc.perform(put("/api/products/{id}", product.id())
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name")
                        .value("Monitor actualizado"))
                .andExpect(jsonPath("$.stock").value(20));
    }

    @Test
    void shouldDeleteProduct() throws Exception {

        CategoryResponse category = createCategory();
        ProductResponse product = createProduct(category.id());

        mvc.perform(delete("/api/products/{id}", product.id())
                .with(csrf()))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/products/{id}", product.id()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectInvalidProduct() throws Exception {

        CategoryResponse category = createCategory();

        String body = """
                {
                    "name": "",
                    "sku": "",
                    "price": -1.00,
                    "stock": -1,
                    "categoryId": %d
                }
                """.formatted(category.id());

        mvc.perform(post("/api/products")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.name")
                        .exists())
                .andExpect(jsonPath("$.validationErrors.sku")
                        .exists())
                .andExpect(jsonPath("$.validationErrors.price")
                        .exists())
                .andExpect(jsonPath("$.validationErrors.stock")
                        .exists());
    }

    @Test
    void shouldReturnNotFoundForMissingCategory() throws Exception {

        mvc.perform(get("/api/categories/{id}", -1L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldReturnNotFoundForMissingProduct() throws Exception {

        mvc.perform(get("/api/products/{id}", -1L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {

        mvc.perform(post("/api/categories")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    private CategoryResponse createCategory() {

        return categoryService.create(
                new CategoryRequest(
                        "Categoria HTTP",
                        "Descripcion de prueba"
                )
        );
    }

    private ProductResponse createProduct(Long categoryId) {

        return productService.create(
                new ProductRequest(
                        "Producto HTTP",
                        "HTTP-001",
                        new BigDecimal("25.50"),
                        10,
                        categoryId
                )
        );
    }
}