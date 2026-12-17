package com.sportbook.data.security.repository;

import com.sportbook.data.security.entity.UserAccountEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserAccountRepository extends JpaRepository<UserAccountEntity, Integer> {

    List<UserAccountEntity> findAllByOrderByUserIDAsc();

    Optional<UserAccountEntity> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    @Query("select count(distinct account) from UserAccountEntity account join account.roles role where role = :role")
    long countAccountsWithRole(@Param("role") String role);
}
