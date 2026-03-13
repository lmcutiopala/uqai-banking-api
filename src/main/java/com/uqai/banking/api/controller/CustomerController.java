package com.uqai.banking.api.controller;

import com.uqai.banking.api.dto.CustomerAccountSummaryItemResponse;
import com.uqai.banking.api.dto.CustomerAccountsSummaryResponse;
import com.uqai.banking.application.result.CustomerSummaryResult;
import com.uqai.banking.application.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * HTTP entry point for customer financial summary queries.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Tag(name = "Customers")
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    /**
     * Constructs a {@code CustomerController} with the required service dependency.
     *
     * @param customerService the service handling customer queries
     */
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /**
     * Returns the aggregated financial summary for a customer, including all accounts.
     *
     * @param customerId the unique identifier of the customer
     * @return customer accounts summary response
     */
    @Operation(summary = "Get financial summary for a customer")
    @GetMapping("/{customerId}/accounts-summary")
    public CustomerAccountsSummaryResponse getAccountsSummary(@PathVariable Long customerId) {
        CustomerSummaryResult result = customerService.getAccountsSummary(customerId);
        List<CustomerAccountSummaryItemResponse> accounts = result.accounts().stream()
                .map(item -> new CustomerAccountSummaryItemResponse(item.accountNumber(),
                        item.accountType(), item.balance(), item.currency()))
                .toList();
        return new CustomerAccountsSummaryResponse(result.customerId(), result.customerName(), accounts);
    }
}
