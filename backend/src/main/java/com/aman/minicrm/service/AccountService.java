package com.aman.minicrm.service;

import com.aman.minicrm.dto.AccountRequest;
import com.aman.minicrm.dto.AccountResponse;
import com.aman.minicrm.dto.PageResponse;
import com.aman.minicrm.entity.Account;
import com.aman.minicrm.exception.ResourceNotFoundException;
import com.aman.minicrm.repository.AccountRepository;
import com.aman.minicrm.security.AccessControl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final AccountRepository accounts;
    private final AccessControl access;

    public AccountService(AccountRepository accounts, AccessControl access) {
        this.accounts = accounts;
        this.access = access;
    }

    @Transactional(readOnly = true)
    public PageResponse<AccountResponse> search(String search, int page, int size) {
        Long scope = access.ownerScope();
        Pageable pageable = PageRequest.of(page, size, Sort.by("name"));
        Page<Account> result = (scope == null)
                ? accounts.findByNameContainingIgnoreCase(search, pageable)
                : accounts.findByNameContainingIgnoreCaseAndOwnerId(search, scope, pageable);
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
        accounts.delete(find(id));
    }

    private Account find(Long id) {
        String notFound = "Account " + id + " not found";
        Account account = accounts.findById(id).orElseThrow(() -> new ResourceNotFoundException(notFound));
        access.requireAccess(account.getOwner().getId(), notFound);
        return account;
    }

    private void apply(Account account, AccountRequest request) {
        account.setOwner(access.resolveOwner(request.ownerId(), account.getOwner()));
        account.setName(request.name());
        account.setIndustry(request.industry());
        account.setWebsite(request.website());
    }
}