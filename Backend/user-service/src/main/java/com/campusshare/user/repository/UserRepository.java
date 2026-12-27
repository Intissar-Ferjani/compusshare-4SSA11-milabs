package com.campusshare.user.repository;

import com.campusshare.user.entity.Role;
import com.campusshare.user.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    /** Le profil est chargé dans la même requête SQL. */
    @Override
    @EntityGraph(attributePaths = "profile")
    Optional<User> findById(UUID id);

    @Override
    @EntityGraph(attributePaths = "profile")
    List<User> findAll();

    /** Verrouille les comptes trouvés : deux ADMIN ne peuvent pas se retirer en même temps. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<User> findByRoleAndActiveTrueOrderById(Role role);

    /** Retourne 1 pour la première vérification du compte, 0 ensuite. */
    @Transactional
    @Modifying
    @Query("update User u set u.firstVerifiedAt = :now where u.id = :id and u.firstVerifiedAt is null")
    int markFirstVerification(UUID id, Instant now);

    /** Retourne 0 si un email a déjà été demandé après "limit". */
    @Transactional
    @Modifying
    @Query("update User u set u.lastEmailRequestAt = :now where u.id = :id "
            + "and (u.lastEmailRequestAt is null or u.lastEmailRequestAt < :limit)")
    int reserveEmailRequest(UUID id, Instant now, Instant limit);
}
