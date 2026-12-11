package com.sportbook.common.security.service;

import com.sportbook.common.security.AuthenticationSession;
import com.sportbook.common.security.AuthenticatedUser;
import com.sportbook.common.security.EmailAlreadyRegisteredException;
import com.sportbook.common.security.InvalidCredentialsException;
import com.sportbook.common.security.User;
import com.sportbook.data.security.entity.UserAccountEntity;
import com.sportbook.data.security.repository.UserAccountRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticationService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;

    public AuthenticationService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtTokenService jwtTokenService) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
    }

    @Transactional
    public AuthenticationSession register(String fullName, String email, String phone, String password) {
        String normalizedEmail = normalizeEmail(email);
        if (userAccountRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new EmailAlreadyRegisteredException();
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password must not exceed 72 UTF-8 bytes");
        }

        UserAccountEntity account = new UserAccountEntity();
        account.setFullName(fullName.trim());
        account.setEmail(normalizedEmail);
        account.setPhone(phone == null || phone.isBlank() ? null : phone.trim());
        account.setPasswordHash(passwordEncoder.encode(password));
        account.setRoles(Set.of(User.PLAYER));

        UserAccountEntity savedAccount = userAccountRepository.save(account);
        return createSession(new AuthenticatedUser(savedAccount));
    }

    @Transactional(readOnly = true)
    public AuthenticationSession login(String email, String password) {
        String normalizedEmail = normalizeEmail(email);
        if (password == null || password.isBlank()) {
            throw new InvalidCredentialsException();
        }

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalizedEmail, password));
        } catch (AuthenticationException exception) {
            throw new InvalidCredentialsException();
        }

        if (!(authentication.getPrincipal() instanceof AuthenticatedUser authenticatedUser)) {
            throw new IllegalStateException("Authentication returned an unsupported principal");
        }
        return createSession(authenticatedUser);
    }

    private AuthenticationSession createSession(AuthenticatedUser user) {
        return new AuthenticationSession(
                jwtTokenService.createAccessToken(user),
                jwtTokenService.getExpirationSeconds(),
                user.toUser());
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
