package com.example.jobassignment;

import com.example.jobassignment.repository.CategoryRepository;
import com.example.jobassignment.repository.ExpenseRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ExpenseTrackerApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeEach
    void cleanDatabase() {
        expenseRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @Test
    void shouldPerformCategoryCrud() throws Exception {
        Long categoryId = createCategory("Food");

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Food"));

        mockMvc.perform(put("/api/categories/{id}", categoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Dining"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Dining"));

        mockMvc.perform(delete("/api/categories/{id}", categoryId))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldCreateFilterAndSummarizeExpenses() throws Exception {
        Long foodId = createCategory("Food");
        Long travelId = createCategory("Travel");

        createExpense("Pizza", new BigDecimal("200.00"), "2026-05-24", foodId);
        createExpense("Burger", new BigDecimal("150.50"), "2026-05-10", foodId);
        createExpense("Cab", new BigDecimal("300.00"), "2026-05-02", travelId);
        createExpense("April train", new BigDecimal("500.00"), "2026-04-01", travelId);

        mockMvc.perform(get("/api/expenses")
                        .param("page", "0")
                        .param("size", "10")
                        .param("month", "2026-05"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3))
                .andExpect(jsonPath("$.last").value(true));

        mockMvc.perform(get("/api/expenses")
                        .param("page", "0")
                        .param("size", "10")
                        .param("month", "2026-05")
                        .param("categoryId", foodId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].categoryName").value("Food"));

        mockMvc.perform(get("/api/expenses/summary")
                        .param("month", "2026-05"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.month").value("2026-05"))
                .andExpect(jsonPath("$.total").value(650.50))
                .andExpect(jsonPath("$.byCategory.length()").value(2));
    }

    @Test
    void shouldRejectDuplicateCategory() throws Exception {
        createCategory("Food");

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "food"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Category already exists with name: food"));
    }

    @Test
    void shouldRejectInvalidExpensePayload() throws Exception {
        Long categoryId = createCategory("Food");

        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "",
                                  "amount": -10,
                                  "date": "2026-05-24",
                                  "categoryId": %d
                                }
                                """.formatted(categoryId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.description").exists())
                .andExpect(jsonPath("$.errors.amount").exists());
    }

    @Test
    void shouldPaginateExpensesWithLoadMoreShape() throws Exception {
        Long categoryId = createCategory("Food");

        for (int day = 1; day <= 12; day++) {
            createExpense(
                    "Expense " + day,
                    new BigDecimal("100.00"),
                    "2026-05-%02d".formatted(day),
                    categoryId
            );
        }

        mockMvc.perform(get("/api/expenses")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.last").value(false))
                .andExpect(jsonPath("$.totalPages").value(2));

        mockMvc.perform(get("/api/expenses")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.number").value(1))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void shouldRejectFutureExpenseDate() throws Exception {
        Long categoryId = createCategory("Food");
        String futureDate = LocalDate.now().plusDays(1).toString();

        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Planned expense",
                                  "amount": 100,
                                  "date": "%s",
                                  "categoryId": %d
                                }
                                """.formatted(futureDate, categoryId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Future dates are not allowed. Use today or a previous date."));
    }

    private Long createCategory(String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s"
                                }
                                """.formatted(name)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode jsonNode = objectMapper.readTree(result.getResponse().getContentAsString());
        return jsonNode.get("id").asLong();
    }

    private void createExpense(String description, BigDecimal amount, String date, Long categoryId) throws Exception {
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "%s",
                                  "amount": %s,
                                  "date": "%s",
                                  "categoryId": %d
                                }
                                """.formatted(description, amount.toPlainString(), date, categoryId)))
                .andExpect(status().isCreated());
    }
}
