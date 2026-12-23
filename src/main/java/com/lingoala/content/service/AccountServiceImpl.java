package com.lingoala.content.service;


import com.lingoala.content.domain.Account;
import com.lingoala.content.dto.AccountDto;
import com.lingoala.content.exception.ResourceNotFoundException;
import com.lingoala.content.mapper.AccountMapper;
import com.lingoala.content.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AccountServiceImpl implements AccountService {

    private final UserService userService;
    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;

    @Override
    public Optional<AccountDto> findUnique(AccountDto accountDto) {
        return accountRepository.findByUserId(userService.getCurrentUserId())
                .map(accountMapper::toDto);
    }

    @Override
    public AccountDto create(AccountDto accountDto) {
        return accountMapper.toDto(createCurrent());
    }

    @Override
    public Account createCurrent() {
        var userId = userService.getCurrentUserId();
        var savedAccount = accountRepository.save(Account.builder()
                .userId(userId)
                .build());
        log.info("Account created with id: {}", savedAccount.getId());
        return savedAccount;
    }

    @Override
    @Transactional(readOnly = true)
    public AccountDto readById(Long id) {
        var account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        log.info("Account found with id: {}", id);
        return accountMapper.toDto(account);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountDto> readAll() {
        log.info("Reading all accounts");
        return accountRepository.findAll().stream()
                .map(accountMapper::toDto)
                .toList();
    }

    @Override
    public AccountDto update(Long id, AccountDto accountDto) {
        var existingAccount = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        accountMapper.updateEntityFromDto(accountDto, existingAccount);
        accountRepository.flush();
        log.info("Account updated with id: {}", id);
        return accountMapper.toDto(existingAccount);
    }

    @Override
    public void delete(Long id) {
        accountRepository.deleteById(id);
        log.info("Account deleted with id: {}", id);
    }

    @Override
    public Account readCurrent() {
        var userId = userService.getCurrentUserId();
        return accountRepository
                .findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found for user id: " + userId));
    }
}