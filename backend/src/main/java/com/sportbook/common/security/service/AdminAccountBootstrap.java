package com.sportbook.common.security.service;

import com.sportbook.common.security.User;
import com.sportbook.data.security.entity.UserAccountEntity;
import com.sportbook.data.security.repository.UserAccountRepository;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminAccountBootstrap implements ApplicationRunner {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;
    private final String fullName;

    public AdminAccountBootstrap(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.security.bootstrap-admin.email:}") String email,
            @Value("${app.security.bootstrap-admin.password:}") String password,
            @Value("${app.security.bootstrap-admin.full-name:SportBook Administrator}") String fullName) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        boolean emailMissing = email == null || email.isBlank();
        boolean passwordMissing = password == null || password.isBlank();
        if (emailMissing && passwordMissing) {
            return;
        }
        if (emailMissing || passwordMissing) {
            throw new IllegalStateException(
                    "Set both BOOTSTRAP_ADMIN_EMAIL and BOOTSTRAP_ADMIN_PASSWORD to create the first administrator");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("Bootstrap administrator password must not exceed 72 UTF-8 bytes");
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        UserAccountEntity existingAccount = userAccountRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElse(null);
        if (existingAccount != null) {
            if (existingAccount.getRoles().contains(User.ADMIN)) {
                return;
            }
            if (!passwordEncoder.matches(password, existingAccount.getPasswordHash())) {
                throw new IllegalStateException(
                        "Bootstrap email already belongs to an account with a different password");
            }
            Set<String> roles = new HashSet<>(existingAccount.getRoles());
            roles.add(User.ADMIN);
            existingAccount.setRoles(roles);
            userAccountRepository.save(existingAccount);
            return;
        }

        UserAccountEntity administrator = new UserAccountEntity();
        administrator.setFullName(fullName == null || fullName.isBlank()
                ? "SportBook Administrator" : fullName.trim());
        administrator.setEmail(normalizedEmail);
        administrator.setPasswordHash(passwordEncoder.encode(password));
        administrator.setRoles(Set.of(User.ADMIN));
        userAccountRepository.save(administrator);
    }
}
