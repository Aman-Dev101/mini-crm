package com.aman.minicrm.service;

import com.aman.minicrm.dto.DealRequest;
import com.aman.minicrm.dto.DealResponse;
import com.aman.minicrm.dto.PageResponse;
import com.aman.minicrm.entity.Account;
import com.aman.minicrm.entity.Contact;
import com.aman.minicrm.entity.Deal;
import com.aman.minicrm.entity.DealStage;
import com.aman.minicrm.exception.ResourceNotFoundException;
import com.aman.minicrm.repository.AccountRepository;
import com.aman.minicrm.repository.ContactRepository;
import com.aman.minicrm.repository.DealRepository;
import com.aman.minicrm.security.AccessControl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DealService {

    private final DealRepository deals;
    private final AccountRepository accounts;
    private final ContactRepository contacts;
    private final AccessControl access;

    public DealService(DealRepository deals, AccountRepository accounts,
                       ContactRepository contacts, AccessControl access) {
        this.deals = deals;
        this.accounts = accounts;
        this.contacts = contacts;
        this.access = access;
    }

    @Transactional(readOnly = true)
    public PageResponse<DealResponse> search(DealStage stage, Long accountId, String search, int page, int size) {
        Long scope = access.ownerScope();

        Specification<Deal> spec = (root, query, cb) -> cb.conjunction();
        if (scope != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("owner").get("id"), scope));
        }
        if (stage != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("stage"), stage));
        }
        if (accountId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("account").get("id"), accountId));
        }
        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("title")), pattern));
        }

        Page<Deal> result = deals.findAll(spec,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updatedAt")));
        return new PageResponse<>(
                result.getContent().stream().map(DealResponse::from).toList(),
                page, size, result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public DealResponse get(Long id) {
        return DealResponse.from(find(id));
    }

    @Transactional
    public DealResponse create(DealRequest request) {
        Deal deal = new Deal(); // a new deal always starts as LEAD
        apply(deal, request);
        return DealResponse.from(deals.save(deal));
    }

    @Transactional
    public DealResponse update(Long id, DealRequest request) {
        Deal deal = find(id);
        apply(deal, request);
        return DealResponse.from(deal);
    }

    @Transactional
    public DealResponse changeStage(Long id, DealStage next) {
        Deal deal = find(id);
        if (!deal.getStage().canMoveTo(next)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot move deal from " + deal.getStage() + " to " + next);
        }
        deal.setStage(next);
        return DealResponse.from(deal);
    }

    @Transactional
    public void delete(Long id) {
        deals.delete(find(id));
    }

    private Deal find(Long id) {
        String notFound = "Deal " + id + " not found";
        Deal deal = deals.findById(id).orElseThrow(() -> new ResourceNotFoundException(notFound));
        access.requireAccess(deal.getOwner().getId(), notFound);
        return deal;
    }

    private void apply(Deal deal, DealRequest request) {
        String accountNotFound = "Account " + request.accountId() + " not found";
        Account account = accounts.findById(request.accountId())
                .orElseThrow(() -> new ResourceNotFoundException(accountNotFound));
        access.requireAccess(account.getOwner().getId(), accountNotFound);

        Contact contact = null;
        if (request.contactId() != null) {
            contact = contacts.findById(request.contactId())
                    .orElseThrow(() -> new ResourceNotFoundException("Contact " + request.contactId() + " not found"));
            if (!contact.getAccount().getId().equals(account.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Contact " + contact.getId() + " does not belong to account " + account.getId());
            }
        }

        deal.setAccount(account);
        deal.setContact(contact);
        deal.setOwner(access.resolveOwner(request.ownerId(), deal.getOwner()));
        deal.setTitle(request.title());
        deal.setAmount(request.amount());
        deal.setExpectedCloseDate(request.expectedCloseDate());
    }
}