package com.stilog.be.worktype;

import com.stilog.be.global.error.ApiException;
import com.stilog.be.global.error.ErrorCode;
import com.stilog.be.user.User;
import com.stilog.be.user.UserService;
import com.stilog.be.work.WorkRepository;
import java.util.List;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkTypeService {

    private final WorkTypeRepository workTypeRepository;
    private final WorkRepository workRepository;
    private final UserService userService;

    public WorkTypeService(WorkTypeRepository workTypeRepository, WorkRepository workRepository,
                           UserService userService) {
        this.workTypeRepository = workTypeRepository;
        this.workRepository = workRepository;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public void validateType(Long userId, String name) {
        if (!DefaultWorkTypes.contains(name) && workTypeRepository.countByUserIdAndName(userId, name) == 0) {
            throw new ApiException(ErrorCode.INVALID_WORK_TYPE);
        }
    }

    @Transactional(readOnly = true)
    public List<DefaultWorkTypeGroup> getDefaults(Long userId) {
        return DefaultWorkTypes.groups(userService.getUser(userId).getJob());
    }

    @Transactional(readOnly = true)
    public List<WorkTypeResponse> getAll(Long userId) {
        return workTypeRepository.findWithUsage(userId);
    }

    @Transactional
    public WorkTypeResponse create(Long userId, WorkTypeCreateRequest request) {
        User user = userService.getUser(userId);
        String name = request.name().trim();
        if (DefaultWorkTypes.contains(name) || workTypeRepository.countByUserIdAndName(userId, name) > 0) {
            throw new ApiException(ErrorCode.WORK_TYPE_DUPLICATED);
        }
        try {
            return WorkTypeResponse.from(workTypeRepository.saveAndFlush(new WorkType(user, name)));
        } catch (DataIntegrityViolationException e) {
            // 추가 버튼을 거의 동시에 두 번 누른 경우 DB의 UNIQUE 조건에 걸린다.
            throw new ApiException(ErrorCode.WORK_TYPE_DUPLICATED);
        }
    }

    @Transactional
    public void delete(Long userId, Set<Long> ids) {
        // 작업 생성과 같은 회원 행을 잠가 사용 여부 검사 도중 새 작업이 연결되지 않게 한다.
        userService.lockUser(userId);
        List<WorkType> types = workTypeRepository.findByUserIdAndIdIn(userId, ids);
        if (types.size() != ids.size()) {
            throw new ApiException(ErrorCode.WORK_TYPE_NOT_FOUND);
        }
        List<String> names = types.stream().map(WorkType::getName).toList();
        if (workRepository.countByUserIdAndTypeIn(userId, names) > 0) {
            throw new ApiException(ErrorCode.WORK_TYPE_IN_USE);
        }
        workTypeRepository.deleteAll(types);
    }
}
