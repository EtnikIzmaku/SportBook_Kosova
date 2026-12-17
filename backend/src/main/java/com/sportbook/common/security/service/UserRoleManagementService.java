package com.sportbook.common.security.service;

import com.sportbook.common.security.InvalidRoleAssignmentException;
import com.sportbook.common.security.LastAdministratorException;
import com.sportbook.common.security.User;
import com.sportbook.common.security.UserAccountNotFoundException;
import com.sportbook.common.security.UserAccountSummary;
import com.sportbook.data.security.entity.UserAccountEntity;
import com.sportbook.data.security.repository.UserAccountRepository;
import java.util.List;
import java.util.Set;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserRoleManagementService {

    private static final Set<String> ALLOWED_ROLES = Set.of(User.PLAYER, User.OWNER, User.ADMIN);

    private final UserAccountRepository userAccountRepository;

    public UserRoleManagementService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Transactional(readOnly = true)
    public List<UserAccountSummary> getAllUsers(User administrator) {
        if (administrator == null || !administrator.hasRole(User.ADMIN)) {
            throw new AccessDeniedException("Only an administrator can view user accounts");
        }
        return userAccountRepository.findAllByOrderByUserIDAsc().stream()
                .map(account -> new UserAccountSummary(
                        account.getUserID(), account.getFullName(), account.getEmail(), account.getRoles()))
                .toList();
    }

    @Transactional
    public UserAccountSummary setRoles(User administrator, int targetUserID, Set<String> requestedRoles) {
        if (administrator == null || !administrator.hasRole(User.ADMIN)) {
            throw new AccessDeniedException("Only an administrator can assign user roles");
        }
        if (targetUserID <= 0 || requestedRoles == null || requestedRoles.isEmpty()) {
            throw new InvalidRoleAssignmentException("A valid user ID and at least one role are required");
        }
        if (!ALLOWED_ROLES.containsAll(requestedRoles)) {
            throw new InvalidRoleAssignmentException("Only PLAYER, OWNER and ADMIN roles are allowed");
        }

        UserAccountEntity account = userAccountRepository.findById(targetUserID)
                .orElseThrow(() -> new UserAccountNotFoundException(targetUserID));
        boolean isRemovingAdmin = account.getRoles().contains(User.ADMIN)
                && !requestedRoles.contains(User.ADMIN);
        if (isRemovingAdmin && userAccountRepository.countAccountsWithRole(User.ADMIN) <= 1) {
            throw new LastAdministratorException();
        }

        account.setRoles(requestedRoles);
        UserAccountEntity updated = userAccountRepository.save(account);
        return new UserAccountSummary(
                updated.getUserID(), updated.getFullName(), updated.getEmail(), updated.getRoles());
    }
}
