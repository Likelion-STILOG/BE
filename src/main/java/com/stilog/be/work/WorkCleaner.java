package com.stilog.be.work;

import com.stilog.be.checkpoint.CheckpointRepository;
import com.stilog.be.link.LinkRepository;
import com.stilog.be.user.UserDataCleaner;
import org.springframework.stereotype.Component;

/** 작업을 참조하는 링크와 체크포인트를 먼저 지운 뒤 작업을 지운다. */
@Component
public class WorkCleaner implements UserDataCleaner {

    private final LinkRepository linkRepository;
    private final CheckpointRepository checkpointRepository;
    private final WorkRepository workRepository;

    public WorkCleaner(LinkRepository linkRepository, CheckpointRepository checkpointRepository,
                       WorkRepository workRepository) {
        this.linkRepository = linkRepository;
        this.checkpointRepository = checkpointRepository;
        this.workRepository = workRepository;
    }

    @Override
    public void deleteByUserId(Long userId) {
        linkRepository.deleteByUserId(userId);
        checkpointRepository.deleteByUserId(userId);
        workRepository.deleteByUserId(userId);
    }
}
