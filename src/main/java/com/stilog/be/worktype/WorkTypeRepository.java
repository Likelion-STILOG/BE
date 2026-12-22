package com.stilog.be.worktype;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorkTypeRepository extends JpaRepository<WorkType, Long> {

    @Query("select t from WorkType t where t.user.id = :userId order by t.id")
    List<WorkType> findAllByUserId(@Param("userId") Long userId);

    @Query("select count(t) from WorkType t where t.user.id = :userId and t.name = :name")
    long countByUserIdAndName(@Param("userId") Long userId, @Param("name") String name);

    /** 본인 것만 지우고, 삭제된 행 수를 돌려준다. */
    @Modifying
    @Query("delete from WorkType t where t.id = :id and t.user.id = :userId")
    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Modifying
    @Query("delete from WorkType t where t.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
