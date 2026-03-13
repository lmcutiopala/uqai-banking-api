package com.uqai.banking.application.service;

import com.uqai.banking.application.command.TransferCommand;
import com.uqai.banking.application.port.out.AccountRepositoryPort;
import com.uqai.banking.application.port.out.MovementRepositoryPort;
import com.uqai.banking.application.result.TransferResult;
import com.uqai.banking.domain.exception.BusinessException;
import com.uqai.banking.domain.exception.ErrorCategory;
import com.uqai.banking.domain.model.Account;
import com.uqai.banking.domain.model.Movement;
import com.uqai.banking.domain.model.MovementDirection;
import com.uqai.banking.domain.model.MovementType;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Application service orchestrating fund transfers between accounts with deadlock-safe locking.
 *
 * <p>Accounts are always locked in alphabetical order by account number to prevent deadlocks
 * in concurrent transfer scenarios.</p>
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Service
public class TransferService {

    private final AccountRepositoryPort accountRepository;
    private final MovementRepositoryPort movementRepository;
    private final IdempotencyService idempotencyService;

    /**
     * Constructs a {@code TransferService} with the required dependencies.
     *
     * @param accountRepository  outbound port for account persistence
     * @param movementRepository outbound port for movement persistence
     * @param idempotencyService service for at-most-once execution control
     */
    public TransferService(AccountRepositoryPort accountRepository, MovementRepositoryPort movementRepository,
            IdempotencyService idempotencyService) {
        this.accountRepository = accountRepository;
        this.movementRepository = movementRepository;
        this.idempotencyService = idempotencyService;
    }

    /**
     * Transfers funds from a source account to a target account, ensuring idempotency.
     *
     * @param cmd            transfer command containing source, target, amount, and description
     * @param idempotencyKey unique key identifying this operation; replays are returned without re-executing
     * @return the result of the transfer including updated balances for both accounts
     * @throws com.uqai.banking.domain.exception.BusinessException with {@code SAME_ACCOUNT_TRANSFER} if source and target are identical
     * @throws com.uqai.banking.domain.exception.BusinessException with {@code ACCOUNT_NOT_FOUND} if either account does not exist
     * @throws com.uqai.banking.domain.exception.BusinessException with {@code INSUFFICIENT_FUNDS} if the source balance is insufficient
     */
    public TransferResult transfer(TransferCommand cmd, String idempotencyKey) {
        return idempotencyService.execute("transfer:" + cmd.sourceAccountNumber(), idempotencyKey,
                cmd, TransferResult.class, () -> performTransfer(cmd));
    }

    protected TransferResult performTransfer(TransferCommand cmd) {
        if (cmd.sourceAccountNumber().equals(cmd.targetAccountNumber())) {
            throw new BusinessException(ErrorCategory.VALIDATION, "SAME_ACCOUNT_TRANSFER",
                    "La cuenta origen y destino no pueden ser la misma");
        }

        List<Account> accounts = accountRepository.findByAccountNumbersForUpdate(
                List.of(cmd.sourceAccountNumber(), cmd.targetAccountNumber()));
        if (accounts.size() != 2) {
            throw new BusinessException(ErrorCategory.NOT_FOUND, "ACCOUNT_NOT_FOUND",
                    "Una o ambas cuentas de la transferencia no existen");
        }

        Map<String, Account> accountMap = accounts.stream()
                .collect(Collectors.toMap(Account::getAccountNumber, Function.identity()));
        Account source = accountMap.get(cmd.sourceAccountNumber());
        Account target = accountMap.get(cmd.targetAccountNumber());

        source.withdraw(cmd.amount());
        target.deposit(cmd.amount());

        String operationId = UUID.randomUUID().toString();
        Movement sourceMovement = movementRepository.save(new Movement(source, MovementType.TRANSFERENCIA,
                MovementDirection.DEBIT, cmd.amount(), cmd.description(), operationId, target.getId()));
        movementRepository.save(new Movement(target, MovementType.TRANSFERENCIA,
                MovementDirection.CREDIT, cmd.amount(), cmd.description(), operationId, source.getId()));

        return new TransferResult(operationId, source.getAccountNumber(), target.getAccountNumber(),
                cmd.amount(), source.getBalance(), target.getBalance(), cmd.description(),
                sourceMovement.getCreatedAt());
    }
}
