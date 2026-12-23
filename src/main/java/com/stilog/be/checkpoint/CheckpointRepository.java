package com.stilog.be.checkpoint;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CheckpointRepository extends JpaRepository<Checkpoint, Long> {

    Optional<Checkpoint> findByWorkIdAndCreationKeyKeyHash(Long workId, String keyHash);

    @Query(value = "select c from Checkpoint c where c.work.id = :workId order by c.id desc",
            countQuery = "select count(c) from Checkpoint c where c.work.id = :workId")
    Page<Checkpoint> findPageByWorkId(@Param("workId") Long workId, Pageable pageable);

    @Query("select c from Checkpoint c where c.id = :id and c.work.user.id = :userId")
    Optional<Checkpoint> findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Modifying
    @Query("delete from Checkpoint e where e.work.id = :workId")
    void deleteByWorkId(Long workId);

    @Modifying
    @Query("delete from Checkpoint c where c.work.id in (select w.id from Work w where w.user.id = :userId)")
    void deleteByUserId(@Param("userId") Long userId);
}
