package com.stilog.be.auth;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @Query("select t.user from RefreshToken t where t.id = :id and t.user.id = :userId and t.expiresAt > :now")
    Optional<com.stilog.be.user.User> activeUser(Long id, Long userId, java.time.Instant now);

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    /** 삭제된 행 수를 돌려준다. 같은 토큰으로 동시에 재발급해도 한 요청만 1을 받는다. */
    @Modifying
    @Query("delete from RefreshToken t where t.tokenHash = :tokenHash")
    int deleteByTokenHash(@Param("tokenHash") String tokenHash);

    @Modifying
    @Query("delete from RefreshToken t where t.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
