package com.aman.minicrm.security;

import com.aman.minicrm.entity.User;
import com.aman.minicrm.exception.ResourceNotFoundException;
import com.aman.minicrm.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccessControlTest {

    @Mock
    UserRepository users;

    AccessControl access;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        access = new AccessControl(users);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void loginAs(long id, String role) {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .subject(String.valueOf(id))
                .claim("role", role)
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
    }

    @Test
    void adminHasNoOwnerScope() {
        loginAs(1, "ADMIN");
        assertThat(access.ownerScope()).isNull();
    }

    @Test
    void salesRepIsScopedToOwnId() {
        loginAs(2, "SALES_REP");
        assertThat(access.ownerScope()).isEqualTo(2L);
    }

    @Test
    void adminCanAccessAnyRecord() {
        loginAs(1, "ADMIN");
        assertThatCode(() -> access.requireAccess(99L, "not found")).doesNotThrowAnyException();
    }

    @Test
    void salesRepCanAccessOwnRecord() {
        loginAs(2, "SALES_REP");
        assertThatCode(() -> access.requireAccess(2L, "not found")).doesNotThrowAnyException();
    }

    @Test
    void salesRepGetsNotFoundForSomeoneElsesRecord() {
        loginAs(2, "SALES_REP");
        assertThatThrownBy(() -> access.requireAccess(1L, "Deal 5 not found"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Deal 5 not found");
    }

    @Test
    void salesRepCannotAssignRecordsToSomeoneElse() {
        loginAs(2, "SALES_REP");
        assertThatThrownBy(() -> access.resolveOwner(1L, null))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode().value()).isEqualTo(403));
    }

    @Test
    void salesRepMayAssignRecordsToThemselves() {
        loginAs(2, "SALES_REP");
        User me = new User();
        when(users.findById(2L)).thenReturn(Optional.of(me));

        assertThat(access.resolveOwner(2L, null)).isSameAs(me);
    }

    @Test
    void ownerDefaultsToTheCallerForNewRecords() {
        loginAs(2, "SALES_REP");
        User me = new User();
        when(users.findById(2L)).thenReturn(Optional.of(me));

        assertThat(access.resolveOwner(null, null)).isSameAs(me);
    }

    @Test
    void existingOwnerIsKeptWhenNoneIsRequested() {
        loginAs(1, "ADMIN");
        User existing = new User();

        assertThat(access.resolveOwner(null, existing)).isSameAs(existing);
    }

    @Test
    void adminMayAssignRecordsToAnyone() {
        loginAs(1, "ADMIN");
        User rep = new User();
        when(users.findById(2L)).thenReturn(Optional.of(rep));

        assertThat(access.resolveOwner(2L, null)).isSameAs(rep);
    }

    @Test
    void unauthenticatedCallerGetsUnauthorized() {
        assertThatThrownBy(() -> access.user())
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode().value()).isEqualTo(401));
    }
}