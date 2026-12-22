package com.stilog.be.worktype;

import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorkTypeRepository extends JpaRepository<WorkType, Long> {

    @Query("""
            select new com.stilog.be.worktype.WorkTypeResponse(t.id, t.name, count(w.id))
            from WorkType t left join Work w on w.user = t.user and w.type = t.name
            where t.user.id = :userId
            group by t.id, t.name order by t.id
            """)
    List<WorkTypeResponse> findWithUsage(@Param("userId") Long userId);

    @Query("select count(t) from WorkType t where t.user.id = :userId and t.name = :name")
    long countByUserIdAndName(@Param("userId") Long userId, @Param("name") String name);

    List<WorkType> findByUserIdAndIdIn(Long userId, Set<Long> ids);

    @Modifying
    @Query("delete from WorkType t where t.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
