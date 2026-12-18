package com.aman.minicrm.service;

import com.aman.minicrm.dto.AccountRequest;
import com.aman.minicrm.dto.AccountResponse;
import com.aman.minicrm.dto.PageResponse;
import com.aman.minicrm.entity.Account;
import com.aman.minicrm.entity.User;
import com.aman.minicrm.exception.ResourceNotFoundException;
import com.aman.minicrm.repository.AccountRepository;
import com.aman.minicrm.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final AccountRepository accounts;
    private final UserRepository users;

    public AccountService(AccountRepository accounts, UserRepository users) {
        this.accounts = accounts;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public PageResponse<AccountResponse> search(String search, int page, int size) {
        Page<Account> result = accounts.findByNameContainingIgnoreCase(
                search, PageRequest.of(page, size, Sort.by("name")));
        return new PageResponse<>(
                result.getContent().stream().map(AccountResponse::from).toList(),
                page, size, result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public AccountResponse get(Long id) {
        return AccountResponse.from(find(id));
    }

    @Transactional
    public AccountResponse create(AccountRequest request) {
        Account account = new Account();
        apply(account, request);
        return AccountResponse.from(accounts.save(account));
    }

    @Transactional
    public AccountResponse update(Long id, AccountRequest request) {
        Account account = find(id);
        apply(account, request);
        return AccountResponse.from(account);
    }

    @Transactional
    public void delete(Long id) {
        if (!accounts.existsById(id)) {
            throw new ResourceNotFoundException("Account " + id + " not found");
        }
        accounts.deleteById(id);
    }

    private Account find(Long id) {
        return accounts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account " + id + " not found"));
    }

    private void apply(Account account, AccountRequest request) {
        User owner = users.findById(request.ownerId())
                .orElseThrow(() -> new ResourceNotFoundException("User " + request.ownerId() + " not found"));
        account.setName(request.name());
        account.setIndustry(request.industry());
        account.setWebsite(request.website());
        account.setOwner(owner);
    }
}