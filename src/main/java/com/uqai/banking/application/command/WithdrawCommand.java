package com.uqai.banking.application.command;

import java.math.BigDecimal;

/**
 * Command object carrying input data for a withdrawal use case.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record WithdrawCommand(String accountNumber, BigDecimal amount, String description) {}
