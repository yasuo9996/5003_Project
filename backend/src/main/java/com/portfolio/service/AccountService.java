package com.portfolio.service;

import com.portfolio.dto.AccountDto;
import com.portfolio.entity.Account;
import com.portfolio.exception.BusinessException;
import com.portfolio.repository.AccountRepository;
import com.portfolio.repository.HoldingRepository;
import com.portfolio.repository.TransactionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountService {

    private static final Set<String> ACCOUNT_TYPES =
            Set.of("BROKER", "BANK", "CASH", "CRYPTO_WALLET");
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final HoldingRepository holdingRepository;

    public List<AccountDto> list() {
        return accountRepository.findAll().stream().map(this::toDto).toList();
    }

    public AccountDto get(Long id) {
        return toDto(find(id));
    }

    @Transactional
    public AccountDto create(AccountDto dto) {
        validateType(dto.getType());
        if (accountRepository.existsByName(dto.getName())) {
            throw new BusinessException("Account name already exists: " + dto.getName());
        }
        Account account = new Account();
        apply(account, dto);
        account.setCreatedAt(LocalDateTime.now().format(FMT));
        return toDto(accountRepository.save(account));
    }

    @Transactional
    public AccountDto update(Long id, AccountDto dto) {
        validateType(dto.getType());
        Account account = find(id);
        accountRepository.findByName(dto.getName())
                .filter(existing -> !existing.getAccountId().equals(id))
                .ifPresent(existing -> {
                    throw new BusinessException("Account name already exists: " + dto.getName());
                });
        apply(account, dto);
        return toDto(accountRepository.save(account));
    }

    @Transactional
    public void delete(Long id) {
        Account account = find(id);
        if (transactionRepository.existsByAccount_AccountId(id)) {
            throw new BusinessException("Cannot delete account that still has transactions");
        }
        if (holdingRepository.existsByAccount_AccountId(id)) {
            throw new BusinessException("Cannot delete account that still has holdings");
        }
        accountRepository.delete(account);
    }

    public Account find(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Account not found: " + id));
    }

    private void validateType(String type) {
        if (type == null || !ACCOUNT_TYPES.contains(type)) {
            throw new BusinessException("Invalid account type. Allowed: " + ACCOUNT_TYPES);
        }
    }

    private void apply(Account account, AccountDto dto) {
        account.setName(dto.getName().trim());
        account.setType(dto.getType());
        account.setCurrency(StringUtils.hasText(dto.getCurrency()) ? dto.getCurrency() : "HKD");
        account.setBroker(dto.getBroker());
    }

    public AccountDto toDto(Account account) {
        AccountDto dto = new AccountDto();
        dto.setAccountId(account.getAccountId());
        dto.setName(account.getName());
        dto.setType(account.getType());
        dto.setCurrency(account.getCurrency());
        dto.setBroker(account.getBroker());
        dto.setCreatedAt(account.getCreatedAt());
        return dto;
    }
}
