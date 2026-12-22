# STILOG BE

Spring Boot 4 / Java 17 이상(21 권장) / Gradle

## 실행

DB를 설치하지 않아도 됩니다. 로컬에서는 H2가 `data` 폴더에 파일로 저장됩니다.

| | Mac | Windows |
|---|---|---|
| 테스트 | `./gradlew test` | `.\gradlew test` |
| 서버 실행 | `./gradlew bootRun` | `.\gradlew bootRun` |

Swagger: http://localhost:8080/swagger-ui/index.html

로그인이 필요한 API는 로그인 응답의 `accessToken`을 Swagger의 Authorize 버튼에 넣고 호출합니다.

## 폴더

- `auth`: 회원가입, 로그인, 토큰
- `user`: 회원, 프로필, 탈퇴
- `avatar`: 프로필 사진 (DB에 저장)
- `worktype`: 직군별 기본 유형, 커스텀 작업 유형
- `work`: 작업 목록, 등록, 상세
- `checkpoint`: 체크포인트
- `link`: 작업에 연결한 링크
- `global`: 공통 설정, 에러 처리, 보안

## 공통 규칙

- 경로는 `/api`로 시작합니다.
- 로그인한 사용자 id는 `@LoginUserId Long userId`로 받습니다.
- 에러는 `ErrorCode`에 추가하고 `throw new ApiException(ErrorCode.XXX)`로 던집니다. 응답은 `{ "code", "message" }` 형식입니다.
- 로그인한 사용자 엔티티가 필요하면 `UserService.getUser(userId)`를 씁니다.
- 사용자에게 딸린 데이터를 만들면 `UserDataCleaner`를 구현해 `@Component`로 등록합니다. 회원 탈퇴 때 자동으로 호출됩니다. 예시는 `WorkTypeCleaner`입니다.

## 배포 환경변수

| 이름 | 예시 |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_URL` | `jdbc:mysql://호스트:3306/DB이름` |
| `DB_USERNAME`, `DB_PASSWORD` | |
| `JWT_SECRET` | 32자 이상의 무작위 문자열 |
| `CORS_ALLOWED_ORIGINS` | 프론트 주소. 여러 개면 쉼표로 구분 |
