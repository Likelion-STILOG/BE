package com.stilog.be.avatar;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AvatarRepository extends JpaRepository<Avatar, String> {

    @Modifying
    @Query("delete from Avatar a where a.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
