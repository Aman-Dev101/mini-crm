package com.aman.minicrm.security;

import com.aman.minicrm.entity.Role;
import com.aman.minicrm.entity.User;
import com.aman.minicrm.exception.ResourceNotFoundException;
import com.aman.minicrm.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Answers "who is calling?" and "may they see this record?" for the service layer. */
@Component
public class AccessControl {

    private final UserRepository users;

    public AccessControl(UserRepository users) {
        this.users = users;
    }

    public CurrentUser user() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken token) {
            Jwt jwt = token.getToken();
            return new CurrentUser(Long.valueOf(jwt.getSubject()), Role.valueOf(jwt.getClaimAsString("role")));
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
    }

    /** null means "no restriction" (admin); otherwise only records owned by this user id. */
    public Long ownerScope() {
        CurrentUser me = user();
        return me.isAdmin() ? null : me.id();
    }

    /** Throws 404 (not 403) when a rep asks for someone else's record, so ids are not revealed. */
    public void requireAccess(Long ownerId, String notFoundMessage) {
        CurrentUser me = user();
        if (!me.isAdmin() && !me.id().equals(ownerId)) {
            throw new ResourceNotFoundException(notFoundMessage);
        }
    }

    public User currentUserEntity() {
        return loadUser(user().id());
    }

    /**
     * Decides who owns a record. No owner requested: keep the existing owner, or the caller for new records.
     * Admins may assign anyone; reps may only assign themselves.
     */
    public User resolveOwner(Long requestedOwnerId, User existingOwner) {
        CurrentUser me = user();
        if (requestedOwnerId == null) {
            return existingOwner != null ? existingOwner : loadUser(me.id());
        }
        if (me.isAdmin() || requestedOwnerId.equals(me.id())) {
            return loadUser(requestedOwnerId);
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Sales reps can only assign records to themselves");
    }

    private User loadUser(Long id) {
        return users.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User " + id + " not found"));
    }
}