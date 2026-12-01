package com.yui.finance.transaction.service;

import com.yui.finance.account.entity.Account;
import com.yui.finance.account.repository.AccountRepository;
import com.yui.finance.transaction.dto.TransactionRequest;
import com.yui.finance.transaction.dto.TransactionResponse;
import com.yui.finance.transaction.entity.LedgerEntry;
import com.yui.finance.transaction.entity.Transaction;
import com.yui.finance.transaction.repository.LedgerEntryRepository;
import com.yui.finance.transaction.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.List;
import com.yui.finance.common.exception.ConflictException;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    public TransactionService(AccountRepository accountRepository,
                              TransactionRepository transactionRepository,
                              LedgerEntryRepository ledgerEntryRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }


    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public TransactionResponse deposit(
            TransactionRequest request,
            String idempotencyKey) {

        Transaction existing = findExistingTransaction(idempotencyKey);
        if (existing != null) {
            validateIdempotentRequest(existing, "DEPOSIT", request);
            return toResponse(existing);
        }

        try {
            validateAmount(request.getAmount());

            Account account = getLockedAccount(request.getSourceAccountId());
            validateActiveAccount(account);

            Transaction transaction = createTransaction(
                    "DEPOSIT", null, account, request, idempotencyKey
            );

            account.setBalance(account.getBalance().add(request.getAmount()));
            accountRepository.save(account);

            saveLedgerEntry(transaction, account, request.getAmount(), "CREDIT");

            return toResponse(transaction);

        } catch (IllegalArgumentException exception) {
            saveFailedTransaction("DEPOSIT", request, idempotencyKey);
            throw exception;
        }
    }


    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public TransactionResponse withdraw(
            TransactionRequest request,
            String idempotencyKey) {

        Transaction existing = findExistingTransaction(idempotencyKey);
        if (existing != null) {
            validateIdempotentRequest(existing, "WITHDRAWAL", request);
            return toResponse(existing);
        }

        try {
            validateAmount(request.getAmount());

            Account account = getLockedAccount(request.getSourceAccountId());
            validateActiveAccount(account);
            validateSufficientBalance(account, request.getAmount());

            Transaction transaction = createTransaction(
                    "WITHDRAWAL", account, null, request, idempotencyKey
            );

            account.setBalance(account.getBalance().subtract(request.getAmount()));
            accountRepository.save(account);

            saveLedgerEntry(
                    transaction, account,
                    request.getAmount().negate(), "DEBIT"
            );

            return toResponse(transaction);

        } catch (IllegalArgumentException exception) {
            saveFailedTransaction("WITHDRAWAL", request, idempotencyKey);
            throw exception;
        }
    }


    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public TransactionResponse transfer(
            TransactionRequest request,
            String idempotencyKey) {

        Transaction existing = findExistingTransaction(idempotencyKey);
        if (existing != null) {
            validateIdempotentRequest(existing, "TRANSFER", request);
            return toResponse(existing);
        }

        try {
            validateAmount(request.getAmount());

            if (request.getTargetAccountId() == null) {
                throw new IllegalArgumentException("Target account is required");
            }

            if (request.getSourceAccountId().equals(request.getTargetAccountId())) {
                throw new IllegalArgumentException(
                        "Source and target accounts must be different"
                );
            }

            Long firstId = Math.min(
                    request.getSourceAccountId(),
                    request.getTargetAccountId()
            );

            Long secondId = Math.max(
                    request.getSourceAccountId(),
                    request.getTargetAccountId()
            );

            Account firstAccount = getLockedAccount(firstId);
            Account secondAccount = getLockedAccount(secondId);

            Account sourceAccount = request.getSourceAccountId().equals(firstId)
                    ? firstAccount : secondAccount;

            Account targetAccount = request.getTargetAccountId().equals(firstId)
                    ? firstAccount : secondAccount;

            validateActiveAccount(sourceAccount);
            validateActiveAccount(targetAccount);
            validateSufficientBalance(sourceAccount, request.getAmount());

            if (!sourceAccount.getCurrency().equals(targetAccount.getCurrency())) {
                throw new IllegalArgumentException(
                        "Account currencies must match"
                );
            }

            Transaction transaction = createTransaction(
                    "TRANSFER", sourceAccount, targetAccount,
                    request, idempotencyKey
            );

            sourceAccount.setBalance(
                    sourceAccount.getBalance().subtract(request.getAmount())
            );

            targetAccount.setBalance(
                    targetAccount.getBalance().add(request.getAmount())
            );

            accountRepository.save(sourceAccount);
            accountRepository.save(targetAccount);

            saveLedgerEntry(
                    transaction, sourceAccount,
                    request.getAmount().negate(), "DEBIT"
            );

            saveLedgerEntry(
                    transaction, targetAccount,
                    request.getAmount(), "CREDIT"
            );

            return toResponse(transaction);

        } catch (IllegalArgumentException exception) {
            saveFailedTransaction("TRANSFER", request, idempotencyKey);
            throw exception;
        }
    }


    private Account getLockedAccount(Long accountId) {
        return accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Amount cannot have more than 2 decimal places");
        }
    }

    private void validateActiveAccount(Account account) {
        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalArgumentException("Account is not active");
        }
    }

    private void validateSufficientBalance(Account account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient account balance");
        }
    }

    private Transaction findExistingTransaction(String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency key is required");
        }

        return transactionRepository.findByIdempotencyKey(idempotencyKey)
                .orElse(null);
    }

    private void validateIdempotentRequest(
            Transaction existing,
            String type,
            TransactionRequest request) {

        boolean sameRequest =
                existing.getTransactionType().equals(type)
                        && existing.getAmount().compareTo(request.getAmount()) == 0;

        if (sameRequest && existing.getSourceAccount() != null) {
            sameRequest = existing.getSourceAccount().getId()
                    .equals(request.getSourceAccountId());
        }

        if (sameRequest && existing.getTargetAccount() != null) {
            Long expectedTargetId = "DEPOSIT".equals(type)
                    ? request.getSourceAccountId()
                    : request.getTargetAccountId();

            sameRequest = existing.getTargetAccount().getId()
                    .equals(expectedTargetId);
        }

        if (!sameRequest) {
            throw new ConflictException(
                    "Idempotency key has already been used for a different request"
            );
        }
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactions(
            Long accountId,
            String type,
            String status,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            Pageable pageable) {

        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        if (type != null && !List.of("DEPOSIT", "WITHDRAWAL", "TRANSFER").contains(type)) {
            throw new IllegalArgumentException("Invalid transaction type");
        }

        if (status != null && !List.of("SUCCESS", "FAILED").contains(status)) {
            throw new IllegalArgumentException("Invalid transaction status");
        }

        return transactionRepository.findTransactions(
                accountId,
                type,
                status,
                fromDate,
                toDate,
                pageable
        ).map(this::toResponse);
    }

    private Transaction createTransaction(String type,
                                          Account sourceAccount,
                                          Account targetAccount,
                                          TransactionRequest request,
                                          String idempotencyKey) {

        Transaction transaction = new Transaction();
        transaction.setTransactionNumber("TXN-" + UUID.randomUUID());
        transaction.setTransactionType(type);
        transaction.setSourceAccount(sourceAccount);
        transaction.setTargetAccount(targetAccount);
        transaction.setAmount(request.getAmount());
        transaction.setStatus("SUCCESS");
        transaction.setDescription(request.getDescription());
        transaction.setIdempotencyKey(idempotencyKey);

        return transactionRepository.save(transaction);
    }

    private void saveLedgerEntry(Transaction transaction,
                                 Account account,
                                 BigDecimal amount,
                                 String entryType) {

        LedgerEntry entry = new LedgerEntry();
        entry.setTransaction(transaction);
        entry.setAccount(account);
        entry.setAmount(amount);
        entry.setEntryType(entryType);

        ledgerEntryRepository.save(entry);
    }

    private TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getTransactionNumber(),
                transaction.getTransactionType(),
                transaction.getSourceAccount() != null
                        ? transaction.getSourceAccount().getId() : null,
                transaction.getTargetAccount() != null
                        ? transaction.getTargetAccount().getId() : null,
                transaction.getAmount(),
                transaction.getStatus(),
                transaction.getDescription(),
                transaction.getCreatedAt()
        );
    }

    private void saveFailedTransaction(
            String type,
            TransactionRequest request,
            String idempotencyKey) {

        if (request.getAmount() == null
                || request.getAmount().compareTo(BigDecimal.ZERO) <= 0
                || request.getAmount().stripTrailingZeros().scale() > 2
                || idempotencyKey == null
                || idempotencyKey.isBlank()
                || idempotencyKey.length() > 100) {
            return;
        }

        Transaction transaction = new Transaction();
        transaction.setTransactionNumber("TXN-" + UUID.randomUUID());
        transaction.setTransactionType(type);
        if ("DEPOSIT".equals(type)) {
            accountRepository.findById(request.getSourceAccountId())
                    .ifPresent(transaction::setTargetAccount);

        } else if ("WITHDRAWAL".equals(type)) {
            accountRepository.findById(request.getSourceAccountId())
                    .ifPresent(transaction::setSourceAccount);

        } else if ("TRANSFER".equals(type)) {
            accountRepository.findById(request.getSourceAccountId())
                    .ifPresent(transaction::setSourceAccount);

            accountRepository.findById(request.getTargetAccountId())
                    .ifPresent(transaction::setTargetAccount);
        }
        transaction.setAmount(request.getAmount());
        transaction.setStatus("FAILED");
        transaction.setDescription(request.getDescription());
        transaction.setIdempotencyKey(idempotencyKey);

        transactionRepository.save(transaction);
    }

}
