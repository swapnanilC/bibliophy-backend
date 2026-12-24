package com.Swapnanil.bibliophy_backend.authentication.security;

import com.Swapnanil.bibliophy_backend.user.entity.User;
import com.Swapnanil.bibliophy_backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String identifier)
            throws UsernameNotFoundException {

        User user = userRepository.findByUsernameOrEmail(
                identifier,
                identifier
        ).orElseThrow(() -> new UsernameNotFoundException(
                "User not found"
        ));

        return new CustomUserDetails(user);
    }
}
