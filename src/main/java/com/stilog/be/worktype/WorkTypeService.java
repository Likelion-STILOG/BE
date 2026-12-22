package com.stilog.be.worktype;

import com.stilog.be.global.error.ApiException;
import com.stilog.be.global.error.ErrorCode;
import com.stilog.be.user.User;
import com.stilog.be.user.UserService;
import java.util.List;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkTypeService {

    /** 프론트 화면에 고정된 기본 유형. 프론트 목록이 바뀌면 여기도 맞춘다. */
    private static final Set<String> DEFAULT_TYPES = Set.of(
            "기능 개발", "버그 수정", "코드 리뷰", "기술 조사", "개인 프로젝트",
            "기획", "디자인", "자료 조사", "학습", "테스트");

    private final WorkTypeRepository workTypeRepository;
    private final UserService userService;

    public WorkTypeService(WorkTypeRepository workTypeRepository, UserService userService) {
        this.workTypeRepository = workTypeRepository;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public List<WorkTypeResponse> getAll(Long userId) {
        return workTypeRepository.findAllByUserId(userId).stream()
                .map(WorkTypeResponse::from)
                .toList();
    }

    @Transactional
    public WorkTypeResponse create(Long userId, WorkTypeCreateRequest request) {
        User user = userService.getUser(userId);
        String name = request.name().trim();
        if (DEFAULT_TYPES.contains(name) || workTypeRepository.countByUserIdAndName(userId, name) > 0) {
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
    public void delete(Long userId, Long id) {
        if (workTypeRepository.deleteByIdAndUserId(id, userId) == 0) {
            throw new ApiException(ErrorCode.WORK_TYPE_NOT_FOUND);
        }
    }
}
