package com.aman.minicrm.service;

import com.aman.minicrm.dto.ContactRequest;
import com.aman.minicrm.dto.ContactResponse;
import com.aman.minicrm.dto.PageResponse;
import com.aman.minicrm.entity.Account;
import com.aman.minicrm.entity.Contact;
import com.aman.minicrm.exception.ResourceNotFoundException;
import com.aman.minicrm.repository.AccountRepository;
import com.aman.minicrm.repository.ContactRepository;
import com.aman.minicrm.security.AccessControl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContactService {

    private final ContactRepository contacts;
    private final AccountRepository accounts;
    private final AccessControl access;

    public ContactService(ContactRepository contacts, AccountRepository accounts, AccessControl access) {
        this.contacts = contacts;
        this.accounts = accounts;
        this.access = access;
    }

    @Transactional(readOnly = true)
    public PageResponse<ContactResponse> search(Long accountId, String search, int page, int size) {
        Long scope = access.ownerScope();

        Specification<Contact> spec = (root, query, cb) -> cb.conjunction();
        if (scope != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("account").get("owner").get("id"), scope));
        }
        if (accountId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("account").get("id"), accountId));
        }
        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("firstName")), pattern),
                    cb.like(cb.lower(root.get("lastName")), pattern),
                    cb.like(cb.lower(root.get("email")), pattern)));
        }

        Page<Contact> result = contacts.findAll(spec,
                PageRequest.of(page, size, Sort.by("lastName", "firstName")));
        return new PageResponse<>(
                result.getContent().stream().map(ContactResponse::from).toList(),
                page, size, result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public ContactResponse get(Long id) {
        return ContactResponse.from(find(id));
    }

    @Transactional
    public ContactResponse create(ContactRequest request) {
        Contact contact = new Contact();
        apply(contact, request);
        return ContactResponse.from(contacts.save(contact));
    }

    @Transactional
    public ContactResponse update(Long id, ContactRequest request) {
        Contact contact = find(id);
        apply(contact, request);
        return ContactResponse.from(contact);
    }

    @Transactional
    public void delete(Long id) {
        contacts.delete(find(id));
    }

    private Contact find(Long id) {
        String notFound = "Contact " + id + " not found";
        Contact contact = contacts.findById(id).orElseThrow(() -> new ResourceNotFoundException(notFound));
        access.requireAccess(contact.getAccount().getOwner().getId(), notFound);
        return contact;
    }

    private void apply(Contact contact, ContactRequest request) {
        String notFound = "Account " + request.accountId() + " not found";
        Account account = accounts.findById(request.accountId())
                .orElseThrow(() -> new ResourceNotFoundException(notFound));
        access.requireAccess(account.getOwner().getId(), notFound);

        contact.setAccount(account);
        contact.setFirstName(request.firstName());
        contact.setLastName(request.lastName());
        contact.setEmail(request.email());
        contact.setPhone(request.phone());
        contact.setJobTitle(request.jobTitle());
    }
}