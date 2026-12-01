package com.yui.finance.transaction;

import com.yui.finance.account.dto.AccountRequest;
import com.yui.finance.account.entity.Account;
import com.yui.finance.account.repository.AccountRepository;
import com.yui.finance.account.service.AccountService;
import com.yui.finance.customer.dto.CustomerRequest;
import com.yui.finance.customer.service.CustomerService;
import com.yui.finance.transaction.dto.TransactionRequest;
import com.yui.finance.transaction.dto.TransactionResponse;
import com.yui.finance.transaction.entity.Transaction;
import com.yui.finance.transaction.repository.LedgerEntryRepository;
import com.yui.finance.transaction.repository.TransactionRepository;
import com.yui.finance.transaction.service.TransactionService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TransactionIntegrationTest {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Test
    void shouldDepositSuccessfullyAndPersistData() {

        // 1. Create a customer
        CustomerRequest customerRequest = new CustomerRequest();
        customerRequest.setFirstName("Integration");
        customerRequest.setLastName("Test");
        customerRequest.setEmail("test-" + UUID.randomUUID() + "@example.com");
        customerRequest.setPhone("5551234567");

        var customer = customerService.createCustomer(customerRequest);

        // 2. Create an account for the customer
        AccountRequest accountRequest = new AccountRequest();
        accountRequest.setCustomerId(customer.getId());
        accountRequest.setCurrency("TRY");

        var account = accountService.createAccount(accountRequest);

        // 3. Deposit 1000 TRY
        TransactionRequest transactionRequest = new TransactionRequest();
        transactionRequest.setSourceAccountId(account.getId());
        transactionRequest.setAmount(new BigDecimal("1000.00"));
        transactionRequest.setDescription("Integration test deposit");

        String idempotencyKey = "integration-" + UUID.randomUUID();

        TransactionResponse transaction = transactionService.deposit(
                transactionRequest,
                idempotencyKey
        );

        // 4. Verify the account balance in the database
        Account savedAccount = accountRepository.findById(account.getId())
                .orElseThrow();

        assertEquals(
                0,
                new BigDecimal("1000.00").compareTo(savedAccount.getBalance())
        );

        // 5. Verify the transaction was persisted
        Transaction savedTransaction = transactionRepository.findById(transaction.getId())
                .orElseThrow();

        assertEquals("DEPOSIT", savedTransaction.getTransactionType());
        assertEquals("SUCCESS", savedTransaction.getStatus());

        // 6. Verify the ledger entry was persisted
        long ledgerEntryCount = ledgerEntryRepository.findAll()
                .stream()
                .filter(entry -> entry.getTransaction().getId()
                        .equals(savedTransaction.getId()))
                .count();

        assertEquals(1, ledgerEntryCount);
    }


    @Test
    void shouldTransferSuccessfullyAndPersistData() {

        // 1. Create a customer
        CustomerRequest customerRequest = new CustomerRequest();
        customerRequest.setFirstName("Transfer");
        customerRequest.setLastName("Test");
        customerRequest.setEmail("transfer-" + UUID.randomUUID() + "@example.com");

        var customer = customerService.createCustomer(customerRequest);

        // 2. Create source account
        AccountRequest sourceRequest = new AccountRequest();
        sourceRequest.setCustomerId(customer.getId());
        sourceRequest.setCurrency("TRY");

        var sourceAccount = accountService.createAccount(sourceRequest);

        // 3. Create target account
        AccountRequest targetRequest = new AccountRequest();
        targetRequest.setCustomerId(customer.getId());
        targetRequest.setCurrency("TRY");

        var targetAccount = accountService.createAccount(targetRequest);

        // 4. Deposit money into source account
        TransactionRequest depositRequest = new TransactionRequest();
        depositRequest.setSourceAccountId(sourceAccount.getId());
        depositRequest.setAmount(new BigDecimal("1000.00"));

        transactionService.deposit(
                depositRequest,
                "transfer-deposit-" + UUID.randomUUID()
        );

        // 5. Transfer 300 TRY
        TransactionRequest transferRequest = new TransactionRequest();
        transferRequest.setSourceAccountId(sourceAccount.getId());
        transferRequest.setTargetAccountId(targetAccount.getId());
        transferRequest.setAmount(new BigDecimal("300.00"));
        transferRequest.setDescription("Integration test transfer");

        TransactionResponse transfer = transactionService.transfer(
                transferRequest,
                "transfer-" + UUID.randomUUID()
        );

        // 6. Verify both account balances
        Account savedSource = accountRepository.findById(sourceAccount.getId())
                .orElseThrow();

        Account savedTarget = accountRepository.findById(targetAccount.getId())
                .orElseThrow();

        assertEquals(0, new BigDecimal("700.00").compareTo(savedSource.getBalance()));
        assertEquals(0, new BigDecimal("300.00").compareTo(savedTarget.getBalance()));

        // 7. Verify transaction
        Transaction savedTransaction = transactionRepository.findById(transfer.getId())
                .orElseThrow();

        assertEquals("TRANSFER", savedTransaction.getTransactionType());
        assertEquals("SUCCESS", savedTransaction.getStatus());

        // 8. Verify ledger entries
        long ledgerCount = ledgerEntryRepository.findAll()
                .stream()
                .filter(entry -> entry.getTransaction().getId()
                        .equals(savedTransaction.getId()))
                .count();

        assertEquals(2, ledgerCount);
    }

}
