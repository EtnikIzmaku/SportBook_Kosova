package com.sportbook.common.security;

import com.sportbook.data.security.entity.UserAccountEntity;
import com.sportbook.data.security.repository.UserAccountRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class UserAccountJwtAuthenticationConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UserAccountRepository userAccountRepository;

    public UserAccountJwtAuthenticationConverter(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Object userIDClaim = jwt.getClaims().get("userID");
        if (!(userIDClaim instanceof Number userID) || userID.intValue() <= 0) {
            throw new BadJwtException("The token does not contain a valid user ID");
        }

        UserAccountEntity account = userAccountRepository.findById(userID.intValue())
                .orElseThrow(() -> new BadJwtException("The token user account no longer exists"));
        if (!account.getEmail().equalsIgnoreCase(jwt.getSubject())) {
            throw new BadJwtException("The token subject does not match the user account");
        }

        AuthenticatedUser principal = new AuthenticatedUser(account);
        return new UsernamePasswordAuthenticationToken(principal, jwt, principal.getAuthorities());
    }
}
