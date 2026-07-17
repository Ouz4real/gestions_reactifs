package com.uasz.reactifs_management.repository;

import com.uasz.reactifs_management.entity.TokenReset;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TokenResetRepository extends JpaRepository<TokenReset, Long> {
    Optional<TokenReset> findByToken(String token);
    void deleteByUtilisateurId(Long utilisateurId);
}
