 package com.bank.accountservice.service;

import com.bank.accountservice.dto.AccountDTO;
import com.bank.accountservice.entity.Account;
import com.bank.accountservice.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Transactional
    public AccountDTO createAccount(AccountDTO accountDTO) {
        Account account = new Account();
        account.setCustomerId(accountDTO.getCustomerId());
        account.setAccountNumber(generateAccountNumber());
        account.setAccountType(accountDTO.getAccountType());
        account.setBalance(BigDecimal.ZERO);
        account.setCurrency("USD");
        account.setStatus("ACTIVE");
        account.setMinimumBalance(accountDTO.getMinimumBalance() != null ? accountDTO.getMinimumBalance() : BigDecimal.ZERO);
        account.setInterestRate(accountDTO.getInterestRate() != null ? accountDTO.getInterestRate() : BigDecimal.ZERO);
        account.setOpenDate(LocalDate.now());

        Account savedAccount = accountRepository.save(account);
        return convertToDTO(savedAccount);
    }

    public AccountDTO getAccountById(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + accountId));
        return convertToDTO(account);
    }

    public AccountDTO getAccountByAccountNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found with account number: " + accountNumber));
        return convertToDTO(account);
    }

    public List<AccountDTO> getAccountsByCustomerId(Long customerId) {
        List<Account> accounts = accountRepository.findByCustomerId(customerId);
        return accounts.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<AccountDTO> getAllAccounts() {
        List<Account> accounts = accountRepository.findAll();
        return accounts.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public AccountDTO updateAccount(Long accountId, AccountDTO accountDTO) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + accountId));

        account.setAccountType(accountDTO.getAccountType());
        account.setMinimumBalance(accountDTO.getMinimumBalance());
        account.setInterestRate(accountDTO.getInterestRate());

        Account updatedAccount = accountRepository.save(account);
        return convertToDTO(updatedAccount);
    }

    @Transactional
    public void closeAccount(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + accountId));

        if (account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new RuntimeException("Cannot close account with non-zero balance");
        }

        account.setStatus("INACTIVE");
        account.setCloseDate(LocalDate.now());
        accountRepository.save(account);
    }

    @Transactional
    public AccountDTO updateAccountStatus(Long accountId, String status) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + accountId));

        account.setStatus(status);
        Account updatedAccount = accountRepository.save(account);
        return convertToDTO(updatedAccount);
    }

    @Transactional
    public AccountDTO updateBalance(Long accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + accountId));

        account.setBalance(account.getBalance().add(amount));
        Account updatedAccount = accountRepository.save(account);
        return convertToDTO(updatedAccount);
    }

    public BigDecimal getAccountBalance(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + accountId));
        return account.getBalance();
    }

    private String generateAccountNumber() {
        String prefix = "ACC";
        Random random = new Random();
        long number = 1000000000L + (long)(random.nextDouble() * 9000000000L);
        String accountNumber = prefix + number;

        // Check if account number already exists
        while (accountRepository.existsByAccountNumber(accountNumber)) {
            number = 1000000000L + (long)(random.nextDouble() * 9000000000L);
            accountNumber = prefix + number;
        }

        return accountNumber;
    }

    private AccountDTO convertToDTO(Account account) {
        AccountDTO dto = new AccountDTO();
        dto.setAccountId(account.getAccountId());
        dto.setCustomerId(account.getCustomerId());
        dto.setAccountNumber(account.getAccountNumber());
        dto.setAccountType(account.getAccountType());
        dto.setBalance(account.getBalance());
        dto.setCurrency(account.getCurrency());
        dto.setStatus(account.getStatus());
        dto.setMinimumBalance(account.getMinimumBalance());
        dto.setInterestRate(account.getInterestRate());
        dto.setOpenDate(account.getOpenDate());
        dto.setCloseDate(account.getCloseDate());
        dto.setCreatedAt(account.getCreatedAt());
        dto.setUpdatedAt(account.getUpdatedAt());
        return dto;
    }
}
