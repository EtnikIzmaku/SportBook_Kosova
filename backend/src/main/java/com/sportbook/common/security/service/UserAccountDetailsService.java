package com.sportbook.common.security.service;

import com.sportbook.common.security.AuthenticatedUser;
import com.sportbook.data.security.repository.UserAccountRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserAccountDetailsService implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;

    public UserAccountDetailsService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        if (email == null || email.isBlank()) {
            throw new UsernameNotFoundException("Email is required");
        }
        return userAccountRepository.findByEmailIgnoreCase(email.trim())
                .map(AuthenticatedUser::new)
                .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
    }
}
