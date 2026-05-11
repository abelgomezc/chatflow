package com.chatflow.user.repository;

import com.chatflow.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Query("""
        SELECT u FROM User u
        WHERE u.active = true
          AND (LOWER(u.username) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :query, '%')))
          AND u.id != :excludeUserId
          AND u.id NOT IN (
              SELECT CASE
                  WHEN a.idSolicitante = :excludeUserId THEN a.idDestinatario
                  ELSE a.idSolicitante
              END
              FROM com.chatflow.friend.entity.Friendship a
              WHERE (a.idSolicitante = :excludeUserId OR a.idDestinatario = :excludeUserId)
                AND a.status = 'BLOQUEADA'
          )
        ORDER BY u.fullName
        """)
    List<User> searchUsers(@Param("query") String query, @Param("excludeUserId") Long excludeUserId);

    @Query("SELECT u FROM User u WHERE u.id IN :ids")
    List<User> findAllByIds(@Param("ids") List<Long> ids);
}
