package com.Swapnanil.bibliophy_backend.common.context;

import com.Swapnanil.bibliophy_backend.authentication.security.CustomUserDetails;
import com.Swapnanil.bibliophy_backend.user.entity.User;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;


@Component
public class CurrentUserContext {

    public User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {

            throw new AuthenticationCredentialsNotFoundException(
                    "No authenticated user found"
            );
        }

        return userDetails.getUser();
    }

    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }
}
