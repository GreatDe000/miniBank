package com.minibank.service;

import com.minibank.entity.BankAccount;
import com.minibank.entity.User;
import com.minibank.entity.enums.AccountStatus;
import com.minibank.exception.AccountNotFoundException;
import com.minibank.exception.UserNotFoundException;
import com.minibank.repository.impl.InMemoryAccountRepository;
import com.minibank.repository.impl.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest {

    private UserService userService;
    private AccountService accountService;
    private User user;

    @BeforeEach
    void setUp() {
        InMemoryUserRepository userRepository =
                new InMemoryUserRepository();

        InMemoryAccountRepository accountRepository =
                new InMemoryAccountRepository();

        userService = new UserService(userRepository);

        accountService = new AccountService(
                accountRepository,
                userRepository
        );

        user = userService.registerUser(
                "Ivan Ivanov", "+79991234567"
        );
    }

    @Test
    void shouldOpenAccount() {
        BankAccount account = accountService.openAccount(user.getId());

        assertNotNull(account.getId());
        assertEquals(user.getId(), account.getUserId());
        assertEquals("MB-000001", account.getAccountNumber());
        assertEquals(BigDecimal.ZERO, account.getBalance());
        assertEquals(AccountStatus.ACTIVE, account.getStatus());
    }

    @Test
    void shouldGenerateUniqueAccountNumbers() {
        BankAccount first = accountService.openAccount(user.getId());
        BankAccount second = accountService.openAccount(user.getId());

        assertNotEquals(first.getAccountNumber(), second.getAccountNumber());
        assertEquals("MB-000001", first.getAccountNumber());
        assertEquals("MB-000002", second.getAccountNumber());
    }

    @Test
    void shouldRejectOpeningAccountForUnknownUser() {
        assertThrows(UserNotFoundException.class,
                () -> accountService.openAccount(999L));

        assertTrue(accountService.getAllAccounts().isEmpty());
    }

    @Test
    void shouldFindAccountById() {
        BankAccount account = accountService.openAccount(user.getId());

        BankAccount found = accountService.getAccountById(account.getId());

        assertEquals(account.getId(), found.getId());
        assertEquals(account.getAccountNumber(), found.getAccountNumber());
    }

    @Test
    void shouldFindAccountByNumber() {
        BankAccount account = accountService.openAccount(user.getId());

        BankAccount found = accountService.getAccountByNumber(
                account.getAccountNumber()
        );

        assertEquals(account.getId(), found.getId());
    }

    @Test
    void shouldThrowExceptionWhenAccountNotFound() {
        assertThrows(AccountNotFoundException.class,
                () -> accountService.getAccountById(999L));

        assertThrows(AccountNotFoundException.class,
                () -> accountService.getAccountByNumber("MB-999999"));
    }

    @Test
    void shouldReturnAllAccounts() {
        BankAccount first = accountService.openAccount(user.getId());
        BankAccount second = accountService.openAccount(user.getId());

        List<BankAccount> accounts = accountService.getAllAccounts();

        assertEquals(2, accounts.size());
        assertTrue(accounts.contains(first));
        assertTrue(accounts.contains(second));
    }

    @Test
    void shouldReturnOnlyAccountsOfSpecifiedUser() {
        User secondUser = userService.registerUser(
                "Petr Petrov", "+79997654321"
        );

        BankAccount first = accountService.openAccount(user.getId());
        BankAccount second = accountService.openAccount(user.getId());

        accountService.openAccount(secondUser.getId());

        List<BankAccount> accounts =
                accountService.getAccountsByUserId(user.getId());

        assertEquals(2, accounts.size());
        assertTrue(accounts.contains(first));
        assertTrue(accounts.contains(second));
    }

    @Test
    void shouldReturnAccountBalance() {
        BankAccount account = accountService.openAccount(user.getId());

        account.deposit(new BigDecimal("500.00"));

        assertEquals(
                new BigDecimal("500.00"),
                accountService.getBalance(account.getId())
        );
    }

    @Test
    void shouldBlockAndUnblockAccount() {
        BankAccount account = accountService.openAccount(user.getId());

        accountService.blockAccount(account.getId());

        assertEquals(
                AccountStatus.BLOCKED,
                accountService.getAccountById(account.getId()).getStatus()
        );

        accountService.unblockAccount(account.getId());

        assertEquals(
                AccountStatus.ACTIVE,
                accountService.getAccountById(account.getId()).getStatus()
        );
    }

    @Test
    void shouldCloseAccountWithZeroBalance() {
        BankAccount account = accountService.openAccount(user.getId());

        accountService.closeAccount(account.getId());

        assertEquals(
                AccountStatus.CLOSED,
                accountService.getAccountById(account.getId()).getStatus()
        );
    }

    @Test
    void shouldRejectClosingAccountWithNonZeroBalance() {
        BankAccount account = accountService.openAccount(user.getId());

        account.deposit(new BigDecimal("100.00"));

        assertThrows(IllegalStateException.class,
                () -> accountService.closeAccount(account.getId()));

        assertEquals(
                AccountStatus.ACTIVE,
                accountService.getAccountById(account.getId()).getStatus()
        );
    }
}