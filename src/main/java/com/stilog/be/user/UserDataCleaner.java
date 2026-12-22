package com.stilog.be.user;

/**
 * 회원이 탈퇴할 때 함께 지울 데이터가 있으면 이 인터페이스를 구현해 {@code @Component}로 등록한다.
 * 탈퇴와 같은 트랜잭션에서, 사용자를 지우기 전에 호출된다.
 */
public interface UserDataCleaner {

    void deleteByUserId(Long userId);
}
