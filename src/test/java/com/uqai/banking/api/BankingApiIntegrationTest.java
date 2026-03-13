package com.uqai.banking.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uqai.banking.infrastructure.persistence.repository.AccountRepository;
import com.uqai.banking.infrastructure.persistence.repository.MovementRepository;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class BankingApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private MovementRepository movementRepository;

    private static final String DEPOSIT_REQUEST = """
            {"amount":100.50,"description":"Deposito prueba"}
            """;

    @Test
    void shouldReturnPaginatedMovements() throws Exception {
        mockMvc.perform(get("/api/accounts/ACC-1001/movements")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Request-ID"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].movementType").value("RETIRO"));
    }

    @Test
    void shouldApplyIdempotentDepositOnlyOnce() throws Exception {
        long initialMovements = movementRepository.countByAccountAccountNumber("ACC-1001");

        String firstResponse = mockMvc.perform(post("/api/accounts/ACC-1001/deposits")
                        .header("Idempotency-Key", "dep-001")
                        .contentType("application/json")
                        .content(DEPOSIT_REQUEST))
                .andExpect(status().isCreated())
                .andExpect(header().exists("X-Request-ID"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String secondResponse = mockMvc.perform(post("/api/accounts/ACC-1001/deposits")
                        .header("Idempotency-Key", "dep-001")
                        .contentType("application/json")
                        .content(DEPOSIT_REQUEST))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode firstJson = objectMapper.readTree(firstResponse);
        JsonNode secondJson = objectMapper.readTree(secondResponse);

        assertThat(secondJson.get("operationId").asText()).isEqualTo(firstJson.get("operationId").asText());
        assertThat(accountRepository.findByAccountNumber("ACC-1001").orElseThrow().getBalance())
                .isEqualByComparingTo("1600.5000");
        assertThat(movementRepository.countByAccountAccountNumber("ACC-1001")).isEqualTo(initialMovements + 1);
    }

    @Test
    void shouldRejectIdempotencyKeyWithDifferentPayload() throws Exception {
        mockMvc.perform(post("/api/accounts/ACC-1001/deposits")
                        .header("Idempotency-Key", "dep-002")
                        .contentType("application/json")
                        .content("""
                                {"amount":100.00,"description":"Deposito A"}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/accounts/ACC-1001/deposits")
                        .header("Idempotency-Key", "dep-002")
                        .contentType("application/json")
                        .content("""
                                {"amount":150.00,"description":"Deposito B"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_REUSED_WITH_DIFFERENT_PAYLOAD"));
    }

    @Test
    void shouldTransferBetweenAccounts() throws Exception {
        long sourceMovements = movementRepository.countByAccountAccountNumber("ACC-1002");
        long targetMovements = movementRepository.countByAccountAccountNumber("ACC-2001");

        mockMvc.perform(post("/api/transfers")
                        .header("Idempotency-Key", "trf-001")
                        .contentType("application/json")
                        .content("""
                                {"sourceAccountNumber":"ACC-1002","targetAccountNumber":"ACC-2001","amount":125.75,"description":"Pago de servicio"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sourceBalance").value(2374.2500))
                .andExpect(jsonPath("$.targetBalance").value(975.7500));

        assertThat(accountRepository.findByAccountNumber("ACC-1002").orElseThrow().getBalance())
                .isEqualByComparingTo("2374.2500");
        assertThat(accountRepository.findByAccountNumber("ACC-2001").orElseThrow().getBalance())
                .isEqualByComparingTo("975.7500");
        assertThat(movementRepository.countByAccountAccountNumber("ACC-1002")).isEqualTo(sourceMovements + 1);
        assertThat(movementRepository.countByAccountAccountNumber("ACC-2001")).isEqualTo(targetMovements + 1);
    }

    @Test
    void shouldReturnCustomerSummary() throws Exception {
        mockMvc.perform(get("/api/customers/1/accounts-summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.customerName").value("Ana Torres"))
                .andExpect(jsonPath("$.accounts.length()").value(2));
    }

    @Test
    void shouldReturnBusinessErrorAndRequestId() throws Exception {
        mockMvc.perform(post("/api/accounts/ACC-1001/withdrawals")
                        .header("Idempotency-Key", "wd-001")
                        .contentType("application/json")
                        .content("""
                                {"amount":999999.00,"description":"Retiro invalido"}
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(header().exists("X-Request-ID"))
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_FUNDS"))
                .andExpect(jsonPath("$.requestId").isNotEmpty());
    }
}
