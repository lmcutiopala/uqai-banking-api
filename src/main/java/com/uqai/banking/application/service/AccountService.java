package com.uqai.banking.application.service;

import com.uqai.banking.application.command.DepositCommand;
import com.uqai.banking.application.command.WithdrawCommand;
import com.uqai.banking.application.port.out.AccountRepositoryPort;
import com.uqai.banking.application.port.out.MovementRepositoryPort;
import com.uqai.banking.application.result.MovementData;
import com.uqai.banking.application.result.MovementPageResult;
import com.uqai.banking.application.result.OperationResult;
import com.uqai.banking.domain.exception.BusinessException;
import com.uqai.banking.domain.exception.ErrorCategory;
import com.uqai.banking.domain.model.Account;
import com.uqai.banking.domain.model.Movement;
import com.uqai.banking.domain.model.MovementDirection;
import com.uqai.banking.domain.model.MovementType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Application service orchestrating account operations: deposits, withdrawals,
 * and paginated movement queries.
 *
 * <p>All mutating operations are wrapped in idempotency control via {@link IdempotencyService}
 * to guarantee at-most-once execution semantics.</p>
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Service
public class AccountService {

    private final AccountRepositoryPort accountRepository;
    private final MovementRepositoryPort movementRepository;
    private final IdempotencyService idempotencyService;

    /**
     * Constructs an {@code AccountService} with the required dependencies.
     *
     * @param accountRepository  outbound port for account persistence
     * @param movementRepository outbound port for movement persistence
     * @param idempotencyService service for at-most-once execution control
     */
    public AccountService(AccountRepositoryPort accountRepository,
            MovementRepositoryPort movementRepository,
            IdempotencyService idempotencyService) {
        this.accountRepository = accountRepository;
        this.movementRepository = movementRepository;
        this.idempotencyService = idempotencyService;
    }

    /**
     * Executes a deposit, ensuring idempotency via the provided key.
     *
     * @param cmd            deposit command containing account number, amount, and description
     * @param idempotencyKey unique key identifying this operation; replays are returned without re-executing
     * @return the result of the deposit operation including updated balance
     * @throws com.uqai.banking.domain.exception.BusinessException with {@code ACCOUNT_NOT_FOUND} if the account does not exist
     */
    public OperationResult deposit(DepositCommand cmd, String idempotencyKey) {
        return idempotencyService.execute(scopeKey("deposit", cmd.accountNumber()), idempotencyKey,
                cmd, OperationResult.class, () -> performDeposit(cmd));
    }

    /**
     * Executes a withdrawal, ensuring idempotency via the provided key.
     *
     * @param cmd            withdrawal command containing account number, amount, and description
     * @param idempotencyKey unique key identifying this operation; replays are returned without re-executing
     * @return the result of the withdrawal operation including updated balance
     * @throws com.uqai.banking.domain.exception.BusinessException with {@code ACCOUNT_NOT_FOUND} if the account does not exist
     * @throws com.uqai.banking.domain.exception.BusinessException with {@code INSUFFICIENT_FUNDS} if balance is insufficient
     */
    public OperationResult withdraw(WithdrawCommand cmd, String idempotencyKey) {
        return idempotencyService.execute(scopeKey("withdraw", cmd.accountNumber()), idempotencyKey,
                cmd, OperationResult.class, () -> performWithdrawal(cmd));
    }

    /**
     * Returns a paginated list of movements for the given account.
     *
     * @param accountNumber the account number to query
     * @param page          zero-based page index
     * @param size          number of items per page
     * @param sortField     field name to sort by
     * @param direction     sort direction
     * @return paginated movement result
     * @throws com.uqai.banking.domain.exception.BusinessException with {@code ACCOUNT_NOT_FOUND} if the account does not exist
     */
    @Transactional(readOnly = true)
    public MovementPageResult getMovements(String accountNumber, int page, int size,
            String sortField, Sort.Direction direction) {
        ensureAccountExists(accountNumber);
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(new Sort.Order(direction, sortField)));
        Page<Movement> movementPage = movementRepository.findByAccountNumber(accountNumber, pageRequest);
        List<MovementData> content = movementPage.getContent().stream()
                .map(m -> new MovementData(m.getId(), m.getMovementType().name(), m.getDirection().name(),
                        m.getAmount(), m.getDescription(), m.getOperationId(), m.getRelatedAccountId(),
                        m.getCreatedAt()))
                .toList();
        return new MovementPageResult(content, movementPage.getNumber(), movementPage.getSize(),
                movementPage.getTotalElements(), movementPage.getTotalPages(), movementPage.hasNext());
    }

    protected OperationResult performDeposit(DepositCommand cmd) {
        Account account = findAccountForUpdate(cmd.accountNumber());
        account.deposit(cmd.amount());
        String operationId = UUID.randomUUID().toString();
        Movement movement = new Movement(account, MovementType.DEPOSITO, MovementDirection.CREDIT,
                cmd.amount(), cmd.description(), operationId, null);
        Movement saved = movementRepository.save(movement);
        return new OperationResult(operationId, account.getAccountNumber(), cmd.amount(),
                account.getBalance(), MovementType.DEPOSITO.name(), cmd.description(), saved.getCreatedAt());
    }

    protected OperationResult performWithdrawal(WithdrawCommand cmd) {
        Account account = findAccountForUpdate(cmd.accountNumber());
        account.withdraw(cmd.amount());
        String operationId = UUID.randomUUID().toString();
        Movement movement = new Movement(account, MovementType.RETIRO, MovementDirection.DEBIT,
                cmd.amount(), cmd.description(), operationId, null);
        Movement saved = movementRepository.save(movement);
        return new OperationResult(operationId, account.getAccountNumber(), cmd.amount(),
                account.getBalance(), MovementType.RETIRO.name(), cmd.description(), saved.getCreatedAt());
    }

    private void ensureAccountExists(String accountNumber) {
        accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new BusinessException(ErrorCategory.NOT_FOUND, "ACCOUNT_NOT_FOUND",
                        "No existe la cuenta " + accountNumber));
    }

    private Account findAccountForUpdate(String accountNumber) {
        return accountRepository.findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new BusinessException(ErrorCategory.NOT_FOUND, "ACCOUNT_NOT_FOUND",
                        "No existe la cuenta " + accountNumber));
    }

    private String scopeKey(String operation, String accountNumber) {
        return operation + ':' + accountNumber;
    }
}
