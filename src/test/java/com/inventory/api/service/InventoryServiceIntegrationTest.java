package com.inventory.api.service;

import com.inventory.api.dto.CategoryRequest;
import com.inventory.api.dto.CategoryResponse;
import com.inventory.api.dto.ProductRequest;
import com.inventory.api.dto.ProductResponse;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@Transactional
class InventoryServiceIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService productService;

    @Test
    void shouldCreateCategory() {

        CategoryResponse result = categoryService.create(
                new CategoryRequest(
                        "Electronica",
                        "Dispositivos electronicos"
                )
        );

        assertThat(result.id()).isNotNull();
        assertThat(result.name()).isEqualTo("Electronica");
        assertThat(result.description())
                .isEqualTo("Dispositivos electronicos");
    }

    @Test
    void shouldFindCategoryById() {

        CategoryResponse created = categoryService.create(
                new CategoryRequest("Oficina", "Material de oficina")
        );

        CategoryResponse result =
                categoryService.findById(created.id());

        assertThat(result.id()).isEqualTo(created.id());
        assertThat(result.name()).isEqualTo("Oficina");
    }

    @Test
    void shouldListCategories() {

        categoryService.create(
                new CategoryRequest("Categoria A", "Descripcion A")
        );

        categoryService.create(
                new CategoryRequest("Categoria B", "Descripcion B")
        );

        var result = categoryService.findAll(
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent())
                .extracting(CategoryResponse::name)
                .contains("Categoria A", "Categoria B");
    }

    @Test
    void shouldUpdateCategory() {

        CategoryResponse created = categoryService.create(
                new CategoryRequest("Nombre inicial", "Descripcion inicial")
        );

        CategoryResponse updated = categoryService.update(
                created.id(),
                new CategoryRequest("Nombre actualizado", "Nueva descripcion")
        );

        assertThat(updated.id()).isEqualTo(created.id());
        assertThat(updated.name()).isEqualTo("Nombre actualizado");
        assertThat(updated.description()).isEqualTo("Nueva descripcion");
    }

    @Test
    void shouldCreateProduct() {

        CategoryResponse category = categoryService.create(
                new CategoryRequest("Computacion", "Equipos informaticos")
        );

        ProductResponse result = productService.create(
                new ProductRequest(
                        "Teclado",
                        "TEC-001",
                        new BigDecimal("25.50"),
                        15,
                        category.id()
                )
        );

        assertThat(result.id()).isNotNull();
        assertThat(result.name()).isEqualTo("Teclado");
        assertThat(result.sku()).isEqualTo("TEC-001");
        assertThat(result.price()).isEqualByComparingTo("25.50");
        assertThat(result.stock()).isEqualTo(15);
        assertThat(result.category().id()).isEqualTo(category.id());
    }

    @Test
    void shouldFindProductById() {

        CategoryResponse category = categoryService.create(
                new CategoryRequest("Accesorios", "Accesorios de PC")
        );

        ProductResponse created = productService.create(
                new ProductRequest(
                        "Raton",
                        "RAT-001",
                        new BigDecimal("12.00"),
                        20,
                        category.id()
                )
        );

        ProductResponse result =
                productService.findById(created.id());

        assertThat(result.id()).isEqualTo(created.id());
        assertThat(result.name()).isEqualTo("Raton");
        assertThat(result.sku()).isEqualTo("RAT-001");
    }

    @Test
    void shouldUpdateProduct() {

        CategoryResponse category = categoryService.create(
                new CategoryRequest("Monitores", "Pantallas")
        );

        ProductResponse created = productService.create(
                new ProductRequest(
                        "Monitor",
                        "MON-001",
                        new BigDecimal("100.00"),
                        5,
                        category.id()
                )
        );

        ProductResponse updated = productService.update(
                created.id(),
                new ProductRequest(
                        "Monitor actualizado",
                        "MON-001",
                        new BigDecimal("120.00"),
                        8,
                        category.id()
                )
        );

        assertThat(updated.id()).isEqualTo(created.id());
        assertThat(updated.name()).isEqualTo("Monitor actualizado");
        assertThat(updated.price()).isEqualByComparingTo("120.00");
        assertThat(updated.stock()).isEqualTo(8);
    }

    @Test
    void shouldFilterProductsByCategory() {

        CategoryResponse category = categoryService.create(
                new CategoryRequest("Audio", "Equipos de audio")
        );

        CategoryResponse otherCategory = categoryService.create(
                new CategoryRequest("Video", "Equipos de video")
        );

        productService.create(
                new ProductRequest(
                        "Altavoz",
                        "AUD-001",
                        new BigDecimal("30.00"),
                        10,
                        category.id()
                )
        );

        productService.create(
                new ProductRequest(
                        "Camara",
                        "VID-001",
                        new BigDecimal("80.00"),
                        4,
                        otherCategory.id()
                )
        );

        var result = productService.findByCategory(
                category.id(),
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent())
                .extracting(ProductResponse::name)
                .contains("Altavoz")
                .doesNotContain("Camara");
    }
}