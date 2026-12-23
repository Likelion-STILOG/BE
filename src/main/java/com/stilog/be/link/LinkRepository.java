package com.stilog.be.link;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LinkRepository extends JpaRepository<Link, Long> {

    @Query("select l from Link l where l.work.id = :workId order by l.id desc")
    List<Link> findAllByWorkId(@Param("workId") Long workId);

    @Query("select l from Link l where l.id = :id and l.work.user.id = :userId")
    Optional<Link> findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Modifying
    @Query("delete from Link e where e.work.id = :workId")
    void deleteByWorkId(Long workId);

    @Modifying
    @Query("delete from Link l where l.work.id in (select w.id from Work w where w.user.id = :userId)")
    void deleteByUserId(@Param("userId") Long userId);
}
