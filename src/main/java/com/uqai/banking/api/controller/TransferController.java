package com.uqai.banking.api.controller;

import com.uqai.banking.api.dto.TransferRequest;
import com.uqai.banking.api.dto.TransferResponse;
import com.uqai.banking.application.command.TransferCommand;
import com.uqai.banking.application.result.TransferResult;
import com.uqai.banking.application.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * HTTP entry point for fund transfer operations between accounts.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Tag(name = "Transfers")
@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferService transferService;

    /**
     * Constructs a {@code TransferController} with the required service dependency.
     *
     * @param transferService the service handling transfer operations
     */
    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    /**
     * Transfers funds from a source account to a target account.
     *
     * @param idempotencyKey idempotency key for this operation
     * @param request        transfer request containing source, target, amount, and description
     * @return the result of the transfer operation
     */
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Transfer funds between accounts")
    @PostMapping
    public TransferResponse transfer(
            @Parameter(description = "Idempotency key for this operation") @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody TransferRequest request) {
        TransferCommand cmd = new TransferCommand(request.sourceAccountNumber(),
                request.targetAccountNumber(), request.amount(), request.description());
        TransferResult result = transferService.transfer(cmd, idempotencyKey);
        return new TransferResponse(result.operationId(), result.sourceAccountNumber(),
                result.targetAccountNumber(), result.amount(), result.sourceBalance(),
                result.targetBalance(), result.description(), result.processedAt());
    }
}
