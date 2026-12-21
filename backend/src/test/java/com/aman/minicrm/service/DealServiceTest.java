package com.aman.minicrm.service;

import com.aman.minicrm.dto.DealRequest;
import com.aman.minicrm.dto.DealResponse;
import com.aman.minicrm.entity.Account;
import com.aman.minicrm.entity.Contact;
import com.aman.minicrm.entity.Deal;
import com.aman.minicrm.entity.DealStage;
import com.aman.minicrm.entity.User;
import com.aman.minicrm.exception.ResourceNotFoundException;
import com.aman.minicrm.repository.AccountRepository;
import com.aman.minicrm.repository.ContactRepository;
import com.aman.minicrm.repository.DealRepository;
import com.aman.minicrm.security.AccessControl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DealServiceTest {

    @Mock
    DealRepository deals;
    @Mock
    AccountRepository accounts;
    @Mock
    ContactRepository contacts;
    @Mock
    AccessControl access;

    @InjectMocks
    DealService service;

    private static User user(String name) {
        User user = new User();
        user.setFullName(name);
        return user;
    }

    private static Account account(long id, User owner) {
        Account account = new Account();
        ReflectionTestUtils.setField(account, "id", id);
        account.setName("Acme");
        account.setOwner(owner);
        return account;
    }

    private static Deal dealIn(DealStage stage) {
        User owner = user("Owner");
        Deal deal = new Deal();
        deal.setAccount(account(5L, owner));
        deal.setOwner(owner);
        deal.setTitle("Test deal");
        deal.setAmount(new BigDecimal("100.00"));
        deal.setStage(stage);
        return deal;
    }

    @Test
    void movesLeadToQualified() {
        Deal deal = dealIn(DealStage.LEAD);
        when(deals.findById(1L)).thenReturn(Optional.of(deal));

        DealResponse response = service.changeStage(1L, DealStage.QUALIFIED);

        assertThat(response.stage()).isEqualTo(DealStage.QUALIFIED);
    }

    @Test
    void rejectsLeadToWonWithConflict() {
        Deal deal = dealIn(DealStage.LEAD);
        when(deals.findById(1L)).thenReturn(Optional.of(deal));

        assertThatThrownBy(() -> service.changeStage(1L, DealStage.WON))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode().value()).isEqualTo(409))
                .hasMessageContaining("Cannot move deal from LEAD to WON");
        assertThat(deal.getStage()).isEqualTo(DealStage.LEAD);
    }

    @Test
    void wonDealCannotBeReopened() {
        Deal deal = dealIn(DealStage.WON);
        when(deals.findById(1L)).thenReturn(Optional.of(deal));

        assertThatThrownBy(() -> service.changeStage(1L, DealStage.LEAD))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(deal.getStage()).isEqualTo(DealStage.WON);
    }

    @Test
    void hidesDealsOfOtherUsers() {
        Deal deal = dealIn(DealStage.LEAD);
        when(deals.findById(1L)).thenReturn(Optional.of(deal));
        doThrow(new ResourceNotFoundException("Deal 1 not found"))
                .when(access).requireAccess(any(), eq("Deal 1 not found"));

        assertThatThrownBy(() -> service.get(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Deal 1 not found");
    }

    @Test
    void newDealsStartAsLead() {
        User owner = user("Owner");
        when(accounts.findById(5L)).thenReturn(Optional.of(account(5L, owner)));
        when(access.resolveOwner(null, null)).thenReturn(owner);
        when(deals.save(any(Deal.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DealRequest request = new DealRequest(5L, null, null, "New deal", new BigDecimal("250.00"), null);
        DealResponse response = service.create(request);

        assertThat(response.stage()).isEqualTo(DealStage.LEAD);
        assertThat(response.title()).isEqualTo("New deal");
        assertThat(response.ownerName()).isEqualTo("Owner");
    }

    @Test
    void contactMustBelongToTheSameAccount() {
        User owner = user("Owner");
        Contact contact = new Contact();
        ReflectionTestUtils.setField(contact, "id", 9L);
        contact.setAccount(account(6L, owner)); // a different account than the deal's

        when(accounts.findById(5L)).thenReturn(Optional.of(account(5L, owner)));
        when(contacts.findById(9L)).thenReturn(Optional.of(contact));

        DealRequest request = new DealRequest(5L, 9L, null, "Deal", new BigDecimal("10.00"), null);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode().value()).isEqualTo(400))
                .hasMessageContaining("does not belong");
    }
}