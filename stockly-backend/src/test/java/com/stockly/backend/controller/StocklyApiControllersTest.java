package com.stockly.backend.controller;

import com.stockly.backend.model.Category;
import com.stockly.backend.model.Product;
import com.stockly.backend.model.Supplier;
import com.stockly.backend.repository.CategoryRepository;
import com.stockly.backend.repository.InventoryRecordRepository;
import com.stockly.backend.repository.ProductRepository;
import com.stockly.backend.repository.SaleRepository;
import com.stockly.backend.repository.SupplierRepository;
import com.stockly.backend.repository.UserRepository;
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
class StocklyApiControllersTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private InventoryRecordRepository inventoryRecordRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private UserRepository userRepository;

    private Category electronics;
    private Supplier acmeSupplier;
    private Product keyboard;
    private Product webcam;

    @BeforeEach
    void setUp() {
        saleRepository.deleteAll();
        inventoryRecordRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        supplierRepository.deleteAll();
        userRepository.deleteAll();

        electronics = categoryRepository.save(new Category("Electronics", "Office hardware"));
        acmeSupplier = supplierRepository.save(new Supplier("Acme Tech", "sales@acmetech.example", "9876543210"));
        keyboard = productRepository.save(new Product("Mechanical Keyboard", "SKU-KEY-01", 1500.0, 12, electronics, acmeSupplier));
        webcam = productRepository.save(new Product("HD Webcam", "SKU-CAM-01", 2200.0, 4, electronics, acmeSupplier));
    }

    @Test
    void authRegisterAndLoginFlow() throws Exception {
        String registerJson = """
                {
                  "fullName": "Sakthi Praveen",
                  "email": "sakthi@stockly.example",
                  "password": "secret123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("sakthi@stockly.example"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.message").value("Registration successful"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"));

        String loginJson = """
                {
                  "email": "sakthi@stockly.example",
                  "password": "secret123"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Login successful"));

        String wrongPasswordJson = """
                {
                  "email": "sakthi@stockly.example",
                  "password": "wrong"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(wrongPasswordJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"));
    }

    @Test
    void categoryCrudAndConflictHandling() throws Exception {
        String createJson = """
                {
                  "name": "Networking",
                  "description": "Routers and switches"
                }
                """;

        String responseBody = mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Networking"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Deleting a category still referenced by products triggers DATA_CONFLICT (409)
        mockMvc.perform(delete("/api/categories/" + electronics.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("DATA_CONFLICT"));

        long createdId = extractJsonId(responseBody);
        String updateJson = """
                {
                  "name": "Networking Gear",
                  "description": "Updated description"
                }
                """;

        mockMvc.perform(put("/api/categories/" + createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Networking Gear"));

        mockMvc.perform(delete("/api/categories/" + createdId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/categories/" + createdId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void supplierCrudEndpoints() throws Exception {
        String createJson = """
                {
                  "name": "Global Peripherals",
                  "email": "orders@global.example",
                  "phone": "9123456780"
                }
                """;

        String responseBody = mockMvc.perform(post("/api/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Global Peripherals"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        long createdId = extractJsonId(responseBody);

        mockMvc.perform(get("/api/suppliers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        String updateJson = """
                {
                  "name": "Global Peripherals Ltd",
                  "email": "support@global.example",
                  "phone": "9123456780"
                }
                """;

        mockMvc.perform(put("/api/suppliers/" + createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Global Peripherals Ltd"));

        mockMvc.perform(delete("/api/suppliers/" + createdId))
                .andExpect(status().isNoContent());
    }

    @Test
    void inventoryAdjustLowStockAndMovements() throws Exception {
        mockMvc.perform(get("/api/inventory/low-stock").param("threshold", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].sku").value("SKU-CAM-01"));

        String restockJson = """
                {
                  "productId": %d,
                  "quantityDelta": 6,
                  "changeType": "RESTOCK",
                  "note": "Monthly restock"
                }
                """.formatted(webcam.getId());

        mockMvc.perform(post("/api/inventory/adjust")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(restockJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.changeType").value("RESTOCK"))
                .andExpect(jsonPath("$.resultingStock").value(10));

        mockMvc.perform(get("/api/inventory/movements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        String overDeductJson = """
                {
                  "productId": %d,
                  "quantityDelta": -999,
                  "changeType": "ADJUSTMENT",
                  "note": "Invalid deduction"
                }
                """.formatted(webcam.getId());

        mockMvc.perform(post("/api/inventory/adjust")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(overDeductJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"));
    }

    @Test
    void salesAndDashboardSummaryFlow() throws Exception {
        String saleJson = """
                {
                  "customerName": "Acme Retail",
                  "items": [
                    { "productId": %d, "quantity": 2 },
                    { "productId": %d, "quantity": 1 }
                  ]
                }
                """.formatted(keyboard.getId(), webcam.getId());

        String saleBody = mockMvc.perform(post("/api/sales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(saleJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerName").value("Acme Retail"))
                .andExpect(jsonPath("$.totalAmount").value(5200.0))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        long saleId = extractJsonId(saleBody);

        mockMvc.perform(get("/api/sales"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/sales/" + saleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAmount").value(5200.0));

        // keyboard stock: 12 - 2 = 10; webcam stock: 4 - 1 = 3
        // total inventory value = 10 * 1500 + 3 * 2200 = 21600.0
        mockMvc.perform(get("/api/dashboard/summary").param("lowStockThreshold", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProducts").value(2))
                .andExpect(jsonPath("$.totalCategories").value(1))
                .andExpect(jsonPath("$.totalSuppliers").value(1))
                .andExpect(jsonPath("$.lowStockCount").value(1))
                .andExpect(jsonPath("$.totalInventoryValue").value(21600.0))
                .andExpect(jsonPath("$.totalSalesCount").value(1))
                .andExpect(jsonPath("$.totalRevenue").value(5200.0));

        // Deleting a product that has inventory movements and sale items should succeed
        mockMvc.perform(delete("/api/products/" + keyboard.getId()))
                .andExpect(status().isNoContent());

        // Clear all sales history
        mockMvc.perform(delete("/api/sales"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/sales"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void malformedJsonReturnsInvalidRequest() throws Exception {
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"));
    }

    private long extractJsonId(String json) {
        int idx = json.indexOf("\"id\":");
        if (idx < 0) {
            throw new IllegalStateException("Expected id field in JSON: " + json);
        }
        int start = idx + 5;
        while (start < json.length() && !Character.isDigit(json.charAt(start))) {
            start++;
        }
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) {
            end++;
        }
        return Long.parseLong(json.substring(start, end));
    }
}
