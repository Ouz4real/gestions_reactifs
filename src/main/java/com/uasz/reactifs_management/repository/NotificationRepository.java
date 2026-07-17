package com.uasz.reactifs_management.repository;

import com.uasz.reactifs_management.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUtilisateurIdOrderByDateCreationDesc(Long utilisateurId);

    List<Notification> findByUtilisateurIdAndLuFalseOrderByDateCreationDesc(Long utilisateurId);

    long countByUtilisateurIdAndLuFalse(Long utilisateurId);

    @Modifying
    @Query("UPDATE Notification n SET n.lu = true WHERE n.utilisateur.id = :uid")
    void marquerToutesLues(@Param("uid") Long utilisateurId);

    @Modifying
    @Query("UPDATE Notification n SET n.lu = true WHERE n.id = :id")
    void marquerLue(@Param("id") Long id);
}
