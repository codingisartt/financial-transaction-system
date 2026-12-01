package com.yui.finance.transaction;

import com.yui.finance.account.entity.Account;
import com.yui.finance.account.repository.AccountRepository;
import com.yui.finance.transaction.dto.TransactionRequest;
import com.yui.finance.transaction.dto.TransactionResponse;
import com.yui.finance.transaction.entity.Transaction;
import com.yui.finance.transaction.repository.LedgerEntryRepository;
import com.yui.finance.transaction.repository.TransactionRepository;
import com.yui.finance.transaction.service.TransactionService;
import com.yui.finance.transaction.entity.LedgerEntry;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private LedgerEntryRepository ledgerEntryRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void shouldDepositSuccessfully() {

        Account account = new Account();
        account.setId(1L);
        account.setBalance(new BigDecimal("500.00"));
        account.setStatus("ACTIVE");
        account.setCurrency("TRY");

        when(transactionRepository.findByIdempotencyKey("deposit-test"))
                .thenReturn(Optional.empty());

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(account));

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionRequest request = new TransactionRequest();
        request.setSourceAccountId(1L);
        request.setAmount(new BigDecimal("200.00"));
        request.setDescription("Test deposit");

        TransactionResponse response =
                transactionService.deposit(request, "deposit-test");

        assertEquals(new BigDecimal("700.00"), account.getBalance());
        assertEquals("SUCCESS", response.getStatus());

        verify(accountRepository).save(account);
        verify(ledgerEntryRepository).save(any());
    }

    @Test
    void shouldFailWithdrawalWhenBalanceIsInsufficient() {

        Account account = new Account();
        account.setId(1L);
        account.setBalance(new BigDecimal("100.00"));
        account.setStatus("ACTIVE");
        account.setCurrency("TRY");

        when(transactionRepository.findByIdempotencyKey("withdraw-test"))
                .thenReturn(Optional.empty());

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(account));

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionRequest request = new TransactionRequest();
        request.setSourceAccountId(1L);
        request.setAmount(new BigDecimal("500.00"));
        request.setDescription("Insufficient balance test");

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.withdraw(request, "withdraw-test")
        );

        assertEquals(new BigDecimal("100.00"), account.getBalance());

        verify(accountRepository, never()).save(any(Account.class));
        verify(ledgerEntryRepository, never()).save(any());
        verify(transactionRepository).save(argThat(
                transaction -> "FAILED".equals(transaction.getStatus())
        ));
    }


    @Test
    void shouldTransferSuccessfully() {

        Account source = new Account();
        source.setId(1L);
        source.setBalance(new BigDecimal("1000.00"));
        source.setStatus("ACTIVE");
        source.setCurrency("TRY");

        Account target = new Account();
        target.setId(2L);
        target.setBalance(new BigDecimal("200.00"));
        target.setStatus("ACTIVE");
        target.setCurrency("TRY");

        when(transactionRepository.findByIdempotencyKey("transfer-test"))
                .thenReturn(Optional.empty());

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(source));

        when(accountRepository.findByIdForUpdate(2L))
                .thenReturn(Optional.of(target));

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionRequest request = new TransactionRequest();
        request.setSourceAccountId(1L);
        request.setTargetAccountId(2L);
        request.setAmount(new BigDecimal("500.00"));

        TransactionResponse response =
                transactionService.transfer(request, "transfer-test");

        assertEquals(new BigDecimal("500.00"), source.getBalance());
        assertEquals(new BigDecimal("700.00"), target.getBalance());
        assertEquals("SUCCESS", response.getStatus());

        verify(accountRepository, times(2)).save(any(Account.class));
        verify(ledgerEntryRepository, times(2)).save(any());
    }

    @Test
    void shouldNotProcessDuplicateIdempotencyKey() {

        Transaction existing = new Transaction();
        existing.setTransactionNumber("TXN-EXISTING");
        existing.setTransactionType("DEPOSIT");
        existing.setAmount(new BigDecimal("100.00"));
        existing.setStatus("SUCCESS");

        when(transactionRepository.findByIdempotencyKey("duplicate-test"))
                .thenReturn(Optional.of(existing));

        TransactionRequest request = new TransactionRequest();
        request.setSourceAccountId(1L);
        request.setAmount(new BigDecimal("100.00"));

        TransactionResponse response =
                transactionService.deposit(request, "duplicate-test");

        assertEquals("TXN-EXISTING", response.getTransactionNumber());

        verify(accountRepository, never()).findByIdForUpdate(any());
        verify(accountRepository, never()).save(any());
        verify(ledgerEntryRepository, never()).save(any());
    }

    @Test
    void shouldFailTransferWhenBalanceIsInsufficient() {
        Account source = new Account();
        source.setId(1L);
        source.setBalance(new BigDecimal("100.00"));
        source.setStatus("ACTIVE");
        source.setCurrency("TRY");

        Account target = new Account();
        target.setId(2L);
        target.setBalance(new BigDecimal("200.00"));
        target.setStatus("ACTIVE");
        target.setCurrency("TRY");

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(source));
        when(accountRepository.findByIdForUpdate(2L))
                .thenReturn(Optional.of(target));

        TransactionRequest request = new TransactionRequest();
        request.setSourceAccountId(1L);
        request.setTargetAccountId(2L);
        request.setAmount(new BigDecimal("500.00"));

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.transfer(request, "transfer-test-key"));

        assertEquals(new BigDecimal("100.00"), source.getBalance());
        assertEquals(new BigDecimal("200.00"), target.getBalance());

        verify(accountRepository, never()).save(any(Account.class));
        verify(ledgerEntryRepository, never()).save(any(LedgerEntry.class));
        verify(transactionRepository).save(argThat(transaction ->
                "FAILED".equals(transaction.getStatus())
        ));
    }

    @Test
    void shouldNotDepositToInactiveAccount() {
        Account account = new Account();
        account.setId(1L);
        account.setBalance(new BigDecimal("500.00"));
        account.setStatus("INACTIVE");
        account.setCurrency("TRY");

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(account));

        TransactionRequest request = new TransactionRequest();
        request.setSourceAccountId(1L);
        request.setAmount(new BigDecimal("100.00"));

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.deposit(request, "inactive-test-key"));

        assertEquals(new BigDecimal("500.00"), account.getBalance());

        verify(accountRepository, never()).save(any(Account.class));
        verify(ledgerEntryRepository, never()).save(any(LedgerEntry.class));
    }

    @Test
    void shouldNotWithdrawFromInactiveAccount() {
        Account account = new Account();
        account.setId(1L);
        account.setBalance(new BigDecimal("500.00"));
        account.setStatus("INACTIVE");
        account.setCurrency("TRY");

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(account));

        TransactionRequest request = new TransactionRequest();
        request.setSourceAccountId(1L);
        request.setAmount(new BigDecimal("100.00"));

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.withdraw(request, "inactive-withdraw-key"));

        assertEquals(new BigDecimal("500.00"), account.getBalance());

        verify(accountRepository, never()).save(any(Account.class));
        verify(ledgerEntryRepository, never()).save(any(LedgerEntry.class));
    }

    @Test
    void shouldNotTransferBetweenDifferentCurrencies() {
        Account source = new Account();
        source.setId(1L);
        source.setBalance(new BigDecimal("1000.00"));
        source.setStatus("ACTIVE");
        source.setCurrency("TRY");

        Account target = new Account();
        target.setId(2L);
        target.setBalance(new BigDecimal("200.00"));
        target.setStatus("ACTIVE");
        target.setCurrency("USD");

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(source));
        when(accountRepository.findByIdForUpdate(2L))
                .thenReturn(Optional.of(target));

        TransactionRequest request = new TransactionRequest();
        request.setSourceAccountId(1L);
        request.setTargetAccountId(2L);
        request.setAmount(new BigDecimal("100.00"));

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.transfer(request, "currency-test-key"));

        assertEquals(new BigDecimal("1000.00"), source.getBalance());
        assertEquals(new BigDecimal("200.00"), target.getBalance());

        verify(accountRepository, never()).save(any(Account.class));
        verify(ledgerEntryRepository, never()).save(any(LedgerEntry.class));
    }
}
