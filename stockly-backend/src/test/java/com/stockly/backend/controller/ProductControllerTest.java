package com.stockly.backend.controller;

import com.stockly.backend.model.Category;
import com.stockly.backend.model.Product;
import com.stockly.backend.model.Supplier;
import com.stockly.backend.repository.CategoryRepository;
import com.stockly.backend.repository.ProductRepository;
import com.stockly.backend.repository.SupplierRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    private Category electronics;
    private Category hardware;
    private Supplier acmeSupplier;
    private Product existingMouse;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        supplierRepository.deleteAll();

        electronics = categoryRepository.save(new Category("Electronics", "Computer peripherals"));
        hardware = categoryRepository.save(new Category("Hardware", "POS and scanning devices"));
        acmeSupplier = supplierRepository.save(new Supplier("Acme Tech", "sales@acmetech.example", "9876543210"));

        existingMouse = productRepository.save(
                new Product("Wireless Mouse", "SKU-MOU-01", 650.0, 25, electronics, acmeSupplier));
        productRepository.save(
                new Product("Barcode Scanner", "SKU-SCN-01", 1800.0, 6, hardware, acmeSupplier));
    }

    @Test
    void healthEndpointReturnsUpStatus() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.application").value("stockly-backend"))
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void getProductsReturnsPersistedEntitiesAndFiltersByCategory() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].categoryName").value("Electronics"))
                .andExpect(jsonPath("$[0].supplierName").value("Acme Tech"));

        mockMvc.perform(get("/api/products").param("category", "hardware"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Barcode Scanner"));
    }

    @Test
    void postPutAndDeletePersistThroughJpaRepository() throws Exception {
        String createJson = """
                {
                  "name": "USB-C Hub",
                  "sku": "SKU-HUB-01",
                  "price": 1200.0,
                  "stockQuantity": 15,
                  "categoryId": %d,
                  "supplierId": %d
                }
                """.formatted(electronics.getId(), acmeSupplier.getId());

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("USB-C Hub"))
                .andExpect(jsonPath("$.categoryName").value("Electronics"))
                .andExpect(jsonPath("$.supplierName").value("Acme Tech"));

        String updateJson = """
                {
                  "name": "Wireless Mouse Pro",
                  "sku": "SKU-MOU-01",
                  "price": 850.0,
                  "stockQuantity": 30,
                  "categoryId": %d,
                  "supplierId": %d
                }
                """.formatted(electronics.getId(), acmeSupplier.getId());

        mockMvc.perform(put("/api/products/" + existingMouse.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Wireless Mouse Pro"))
                .andExpect(jsonPath("$.price").value(850.0));

        mockMvc.perform(delete("/api/products/" + existingMouse.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/products/" + existingMouse.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void invalidCategoryOrNegativePriceReturnsProperHttpError() throws Exception {
        String missingCategoryJson = """
                {
                  "name": "Unknown Item",
                  "sku": "SKU-UNK-01",
                  "price": 100.0,
                  "stockQuantity": 2,
                  "categoryId": 99999,
                  "supplierId": null
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(missingCategoryJson))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("RESOURCE_NOT_FOUND"));

        String negativePriceJson = """
                {
                  "name": "Faulty Item",
                  "sku": "SKU-BAD-01",
                  "price": -50.0,
                  "stockQuantity": 5,
                  "categoryId": %d
                }
                """.formatted(electronics.getId());

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(negativePriceJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"));
    }
}
