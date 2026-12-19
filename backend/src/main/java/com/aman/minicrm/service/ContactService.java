
package com.aman.minicrm.service;

import com.aman.minicrm.dto.ContactRequest;
import com.aman.minicrm.dto.ContactResponse;
import com.aman.minicrm.dto.PageResponse;
import com.aman.minicrm.entity.Account;
import com.aman.minicrm.entity.Contact;
import com.aman.minicrm.exception.ResourceNotFoundException;
import com.aman.minicrm.repository.AccountRepository;
import com.aman.minicrm.repository.ContactRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContactService {

    private final ContactRepository contacts;
    private final AccountRepository accounts;

    public ContactService(ContactRepository contacts, AccountRepository accounts) {
        this.contacts = contacts;
        this.accounts = accounts;
    }

    @Transactional(readOnly = true)
    public PageResponse<ContactResponse> search(Long accountId, String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("lastName", "firstName"));
        Page<Contact> result = (accountId == null)
                ? contacts.search(search, pageable)
                : contacts.searchInAccount(accountId, search, pageable);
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
        if (!contacts.existsById(id)) {
            throw new ResourceNotFoundException("Contact " + id + " not found");
        }
        contacts.deleteById(id);
    }

    private Contact find(Long id) {
        return contacts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact " + id + " not found"));
    }

    private void apply(Contact contact, ContactRequest request) {
        Account account = accounts.findById(request.accountId())
                .orElseThrow(() -> new ResourceNotFoundException("Account " + request.accountId() + " not found"));
        contact.setAccount(account);
        contact.setFirstName(request.firstName());
        contact.setLastName(request.lastName());
        contact.setEmail(request.email());
        contact.setPhone(request.phone());
        contact.setJobTitle(request.jobTitle());
    }
}