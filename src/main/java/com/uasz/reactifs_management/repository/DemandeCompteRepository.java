package com.uasz.reactifs_management.repository;

import com.uasz.reactifs_management.entity.DemandeCompte;
import com.uasz.reactifs_management.entity.StatutDemandeCompte;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DemandeCompteRepository extends JpaRepository<DemandeCompte, Long> {

    boolean existsByEmail(String email);

    boolean existsByEmailAndStatut(String email, StatutDemandeCompte statut);

    List<DemandeCompte> findByStatutOrderByDateCreationDesc(StatutDemandeCompte statut);
}
