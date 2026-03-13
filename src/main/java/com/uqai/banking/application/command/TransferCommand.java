package com.uqai.banking.application.command;

import java.math.BigDecimal;

/**
 * Command object carrying input data for a fund transfer use case.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
public record TransferCommand(String sourceAccountNumber, String targetAccountNumber, BigDecimal amount, String description) {}
