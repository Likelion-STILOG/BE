package com.stilog.be.work;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorkRepository extends JpaRepository<Work, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from Work w where w.id = :id and w.user.id = :userId")
    Optional<Work> lockOwned(Long id, Long userId);

    Optional<Work> findByUserIdAndCreationKeyKeyHash(Long userId, String keyHash);

    @Query(value = "select w from Work w where w.user.id = :userId order by w.lastActivityAt desc, w.id desc",
            countQuery = "select count(w) from Work w where w.user.id = :userId")
    Page<Work> findPageByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("select w from Work w where w.id = :id and w.user.id = :userId")
    Optional<Work> findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Query("select count(w) from Work w where w.user.id = :userId and w.type in :types")
    long countByUserIdAndTypeIn(@Param("userId") Long userId, @Param("types") java.util.List<String> types);

    @Modifying
    @Query("delete from Work w where w.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
