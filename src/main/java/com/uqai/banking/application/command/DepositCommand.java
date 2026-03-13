package com.uqai.banking.application.command;

import java.math.BigDecimal;

/**
 * Command object carrying input data for a deposit use case.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record DepositCommand(String accountNumber, BigDecimal amount, String description) {}
