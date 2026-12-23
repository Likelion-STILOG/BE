package com.stilog.be.work;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;

interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    @Query("""
            select new com.stilog.be.work.AttachmentInfo(a.id, a.filename, a.mediaType, a.byteCount)
            from Attachment a where a.work.id = :workId order by a.id desc
            """)
    List<AttachmentInfo> listFiles(Long workId);

    Optional<Attachment> findByIdAndWorkUserId(Long id, Long userId);

    @Modifying
    @Query("delete from Attachment a where a.work.id = :workId")
    void deleteByWorkId(Long workId);

    @Modifying
    @Query("delete from Attachment a where a.work.id in (select w.id from Work w where w.user.id = :userId)")
    void deleteByUserId(Long userId);
}
