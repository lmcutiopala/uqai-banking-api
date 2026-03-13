package com.uqai.banking.application.service;

import com.uqai.banking.application.port.out.AccountRepositoryPort;
import com.uqai.banking.application.port.out.CustomerRepositoryPort;
import com.uqai.banking.application.result.AccountSummaryItem;
import com.uqai.banking.application.result.CustomerSummaryResult;
import com.uqai.banking.domain.exception.BusinessException;
import com.uqai.banking.domain.exception.ErrorCategory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Application service that retrieves aggregated financial data for a customer.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Service
public class CustomerService {

    private final CustomerRepositoryPort customerRepository;
    private final AccountRepositoryPort accountRepository;

    /**
     * Constructs a {@code CustomerService} with the required dependencies.
     *
     * @param customerRepository outbound port for customer persistence
     * @param accountRepository  outbound port for account persistence
     */
    public CustomerService(CustomerRepositoryPort customerRepository, AccountRepositoryPort accountRepository) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
    }

    /**
     * Returns an aggregated financial summary for the given customer, listing all their accounts.
     *
     * @param customerId the customer's unique identifier
     * @return a {@link CustomerSummaryResult} containing the customer's name and accounts
     * @throws com.uqai.banking.domain.exception.BusinessException with {@code CUSTOMER_NOT_FOUND} if the customer does not exist
     */
    @Transactional(readOnly = true)
    public CustomerSummaryResult getAccountsSummary(Long customerId) {
        var customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new BusinessException(ErrorCategory.NOT_FOUND, "CUSTOMER_NOT_FOUND",
                        "No existe el cliente " + customerId));
        List<AccountSummaryItem> accounts = accountRepository.findAllByCustomerIdOrderByAccountNumber(customerId)
                .stream()
                .map(a -> new AccountSummaryItem(a.getAccountNumber(), a.getAccountType().name(),
                        a.getBalance(), a.getCurrency()))
                .toList();
        return new CustomerSummaryResult(customer.getId(), customer.getName(), accounts);
    }
}
