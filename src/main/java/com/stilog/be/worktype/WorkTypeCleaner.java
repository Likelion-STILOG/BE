package com.stilog.be.worktype;

import com.stilog.be.user.UserDataCleaner;
import org.springframework.stereotype.Component;

@Component
public class WorkTypeCleaner implements UserDataCleaner {

    private final WorkTypeRepository workTypeRepository;

    public WorkTypeCleaner(WorkTypeRepository workTypeRepository) {
        this.workTypeRepository = workTypeRepository;
    }

    @Override
    public void deleteByUserId(Long userId) {
        workTypeRepository.deleteByUserId(userId);
    }
}
