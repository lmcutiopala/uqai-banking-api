package com.uqai.banking.api.controller;

import com.uqai.banking.api.dto.AccountOperationResponse;
import com.uqai.banking.api.dto.MonetaryOperationRequest;
import com.uqai.banking.api.dto.MovementResponse;
import com.uqai.banking.api.dto.PageResponse;
import com.uqai.banking.application.command.DepositCommand;
import com.uqai.banking.application.command.WithdrawCommand;
import com.uqai.banking.application.result.MovementData;
import com.uqai.banking.application.result.MovementPageResult;
import com.uqai.banking.application.result.OperationResult;
import com.uqai.banking.application.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * HTTP entry point for account operations: movements, deposits, and withdrawals.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Tag(name = "Accounts")
@Validated
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    /**
     * Constructs an {@code AccountController} with the required service dependency.
     *
     * @param accountService the service handling account operations
     */
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * Returns a paginated list of movements for the given account.
     *
     * @param accountNumber the account whose movements are requested
     * @param page          zero-based page index
     * @param size          number of items per page (1–100)
     * @param sortBy        field to sort by
     * @param direction     sort direction
     * @return paginated movement response
     */
    @Operation(summary = "List paginated movements for an account")
    @GetMapping("/{accountNumber}/movements")
    public PageResponse<MovementResponse> getMovements(
            @PathVariable String accountNumber,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "createdAt") SortableField sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction) {
        MovementPageResult result = accountService.getMovements(accountNumber, page, size, sortBy.name(), direction);
        return toPageResponse(result);
    }

    /**
     * Deposits funds into the specified account.
     *
     * @param accountNumber  the target account number
     * @param idempotencyKey idempotency key for this operation
     * @param request        deposit request containing amount and description
     * @return the result of the deposit operation
     */
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Deposit funds into an account")
    @PostMapping("/{accountNumber}/deposits")
    public AccountOperationResponse deposit(
            @PathVariable String accountNumber,
            @Parameter(description = "Idempotency key for this operation") @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody MonetaryOperationRequest request) {
        DepositCommand cmd = new DepositCommand(accountNumber, request.amount(), request.description());
        OperationResult result = accountService.deposit(cmd, idempotencyKey);
        return toAccountOperationResponse(result);
    }

    /**
     * Withdraws funds from the specified account.
     *
     * @param accountNumber  the source account number
     * @param idempotencyKey idempotency key for this operation
     * @param request        withdrawal request containing amount and description
     * @return the result of the withdrawal operation
     */
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Withdraw funds from an account")
    @PostMapping("/{accountNumber}/withdrawals")
    public AccountOperationResponse withdraw(
            @PathVariable String accountNumber,
            @Parameter(description = "Idempotency key for this operation") @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody MonetaryOperationRequest request) {
        WithdrawCommand cmd = new WithdrawCommand(accountNumber, request.amount(), request.description());
        OperationResult result = accountService.withdraw(cmd, idempotencyKey);
        return toAccountOperationResponse(result);
    }

    private AccountOperationResponse toAccountOperationResponse(OperationResult result) {
        return new AccountOperationResponse(result.operationId(), result.accountNumber(),
                result.amount(), result.balance(), result.movementType(), result.description(),
                result.processedAt());
    }

    private PageResponse<MovementResponse> toPageResponse(MovementPageResult result) {
        List<MovementResponse> content = result.content().stream()
                .map(this::toMovementResponse)
                .toList();
        return new PageResponse<>(content, result.page(), result.size(), result.totalElements(),
                result.totalPages(), result.hasNext());
    }

    private MovementResponse toMovementResponse(MovementData d) {
        return new MovementResponse(d.id(), d.movementType(), d.direction(), d.amount(),
                d.description(), d.operationId(), d.relatedAccountId(), d.createdAt());
    }

    /** Allowed fields for sorting movement queries. */
    enum SortableField {
        createdAt, amount, direction
    }
}
