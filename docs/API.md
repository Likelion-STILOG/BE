# STILOG API 연동 명세

[운영 Swagger](https://be-production-504d09fd.up.railway.app/swagger-ui/index.html) · [배포 PR #10](https://github.com/Likelion-STILOG/BE/pull/10)

기본 주소는 `https://be-production-504d09fd.up.railway.app`이다. 운영 데이터가 변경되므로 테스트용 계정을 사용한다. [OpenAPI JSON](openapi.json)는 운영 명세에서 공개 인증 경로와 파일 응답 형식을 보정한 사본이다.

[전체 API](API.md) · [인증과 토큰](AUTH.md) · [소셜 로그인](../SOCIAL_LOGIN.md) · [연동 변경 사항](../MVP_API.md) · [OpenAPI JSON](openapi.json)

## API 39개

회원은 온보딩 전에도 사용 가능하며 완료는 온보딩 이후만 가능하다. 경로 변수는 실제 값으로 바꾼다. 기본 본문은 JSON이다.

|기능|메서드 및 경로|인증|요청 본문|성공 응답|
|---|---|---|---|---|
|이메일 중복 검사|`POST /api/auth/check-email`|공개|EmailCheckRequest|200 EmailCheckResponse|
|로그인|`POST /api/auth/login`|공개|LoginRequest|200 TokenResponse|
|로그아웃|`POST /api/auth/logout`|공개|RefreshRequest|204 |
|토큰 재발급|`POST /api/auth/refresh`|공개|RefreshRequest|200 TokenResponse|
|회원가입|`POST /api/auth/signup`|공개|SignupRequest|201 TokenResponse|
|설정된 제공자|`GET /api/auth/social/providers`|공개|—|200 KAKAO/NAVER[]|
|소셜 회원가입|`POST /api/auth/social/signup`|공개|Registration|200 TokenResponse|
|인증 결과 교환|`POST /api/auth/social/{provider}/callback`|공개|Callback|200 Result|
|소셜 인증 시작|`POST /api/auth/social/{provider}/start`|공개|—|200 Start|
|프로필 사진 보기|`GET /api/avatars/{id}`|공개|—|200 byte|
|체크포인트 상세|`GET /api/checkpoints/{checkpointId}`|완료|—|200 CheckpointResponse|
|비워 둔 항목 작성|`PATCH /api/checkpoints/{checkpointId}`|완료|CheckpointUpdateRequest|200 CheckpointResponse|
|파일 다운로드|`GET /api/files/{id}`|완료|—|200 binary|
|파일 삭제|`DELETE /api/files/{id}`|완료|—|204 |
|링크 삭제|`DELETE /api/links/{linkId}`|완료|—|204 |
|링크 수정|`PATCH /api/links/{linkId}`|완료|LinkRequest|200 LinkResponse|
|내 프로필 조회|`GET /api/users/me`|회원|—|200 UserResponse|
|회원 탈퇴|`DELETE /api/users/me`|회원|—|204 |
|프로필 저장|`PATCH /api/users/me`|회원|ProfileUpdateRequest|200 UserResponse|
|프로필 사진 변경|`PUT /api/users/me/avatar`|회원|multipart file|200 AvatarResponse|
|기본 이미지로 변경|`DELETE /api/users/me/avatar`|회원|—|204 |
|프로필과 사진 함께 저장|`PATCH /api/users/me/profile`|회원|multipart profile, file 선택|200 UserResponse|
|내 커스텀 유형 목록|`GET /api/work-types`|완료|—|200 WorkTypeResponse[]|
|커스텀 유형 추가|`POST /api/work-types`|완료|WorkTypeCreateRequest|201 WorkTypeResponse|
|선택한 커스텀 유형 일괄 삭제|`POST /api/work-types/batch-delete`|완료|WorkTypeDeleteRequest|204 |
|직군별 기본 유형 목록|`GET /api/work-types/defaults`|완료|—|200 DefaultWorkTypeGroup[]|
|커스텀 유형 삭제|`DELETE /api/work-types/{id}`|완료|—|204 |
|작업 목록|`GET /api/works`|완료|—|200 PageResponseWorkSummary|
|작업 등록|`POST /api/works`|완료|WorkCreateRequest|201 WorkSummary|
|홈 화면의 최근 작업|`GET /api/works/recent`|완료|—|200 WorkSummary[]|
|작업 상세|`GET /api/works/{workId}`|완료|—|200 WorkDetail|
|작업과 연결된 기록, 링크, 파일 삭제|`DELETE /api/works/{workId}`|완료|—|204 |
|작업 수정 및 상태 변경|`PATCH /api/works/{workId}`|완료|WorkUpdateRequest|200 WorkSummary|
|체크포인트 기록 목록|`GET /api/works/{workId}/checkpoints`|완료|—|200 PageResponseCheckpointSummary|
|체크포인트 저장|`POST /api/works/{workId}/checkpoints`|완료|CheckpointCreateRequest|201 CheckpointResponse|
|파일 목록|`GET /api/works/{workId}/files`|완료|—|200 AttachmentInfo[]|
|파일 등록|`POST /api/works/{workId}/files`|완료|multipart file|201 AttachmentInfo|
|링크 목록|`GET /api/works/{workId}/links`|완료|—|200 LinkResponse[]|
|링크 추가|`POST /api/works/{workId}/links`|완료|LinkRequest|201 LinkResponse|

## 데이터 형식

별표는 Swagger에 명시된 필수 입력값이다. 길이 제한과 정규식은 JSON 파일에 포함된다.

- **AttachmentInfo** — `id` int64, `filename` string, `mediaType` string, `byteCount` int32
- **AvatarResponse** — `avatarUrl` string
- **Callback** — `code*` string, `state*` string, `verifier*` string
- **CheckpointCreateRequest** — `kind*` QUICK/STANDARD/DETAILED, `progress` string, `thought` string, `decision` string, `next` string, `memo` string
- **CheckpointResponse** — `id` int64, `kind` QUICK/STANDARD/DETAILED, `progress` string, `thought` string, `decision` string, `next` string, `memo` string, `createdAt` date-time
- **CheckpointSummary** — `id` int64, `kind` QUICK/STANDARD/DETAILED, `progress` string, `createdAt` date-time
- **CheckpointUpdateRequest** — `progress` string, `thought` string, `decision` string, `next` string, `memo` string
- **Consents** — `terms*` boolean, `privacy*` boolean
- **DefaultWorkTypeGroup** — `job` STUDENT/DEVELOPER/DESIGNER/MARKETER/EDUCATOR/ETC, `types` string[]
- **EmailCheckRequest** — `email*` email
- **EmailCheckResponse** — `available` boolean
- **LinkRequest** — `name*` string, `url` string, `category*` WORK/REFERENCE
- **LinkResponse** — `id` int64, `name` string, `url` string, `category` WORK/REFERENCE
- **LoginRequest** — `email*` string, `password*` string
- **PageResponseCheckpointSummary** — `items` CheckpointSummary[], `page` int32, `totalPages` int32, `totalCount` int64
- **PageResponseWorkSummary** — `items` WorkSummary[], `page` int32, `totalPages` int32, `totalCount` int64
- **ProfileUpdateRequest** — `nickname*` string, `job*` STUDENT/DEVELOPER/DESIGNER/MARKETER/EDUCATOR/ETC
- **RefreshRequest** — `refreshToken*` string
- **Registration** — `signupToken*` string, `name*` string, `email*` email, `consents*` Consents
- **Result** — `signupRequired` boolean, `tokens` TokenResponse, `signupToken` string, `name` string, `email` string
- **SignupRequest** — `name*` string, `email*` email, `password*` string, `consents*` Consents
- **Start** — `authorizationUrl` string, `verifier` string
- **TokenResponse** — `accessToken` string, `refreshToken` string, `onboarded` boolean
- **UserResponse** — `id` int64, `name` string, `email` string, `nickname` string, `job` STUDENT/DEVELOPER/DESIGNER/MARKETER/EDUCATOR/ETC, `avatarUrl` string, `onboarded` boolean
- **WorkCreateRequest** — `name*` string, `type*` string, `goal*` string, `links` WorkLink[]
- **WorkDetail** — `id` int64, `name` string, `type` string, `goal` string, `status` IN_PROGRESS/COMPLETED/ARCHIVED, `createdAt` date-time, `recentCheckpoint` CheckpointResponse, `previousCheckpoints` CheckpointSummary[]
- **WorkLink** — `name*` string, `url` string
- **WorkSummary** — `id` int64, `name` string, `type` string, `goal` string, `status` IN_PROGRESS/COMPLETED/ARCHIVED, `lastCheckpointAt` date-time, `lastProgress` string, `next` string
- **WorkTypeCreateRequest** — `name*` string
- **WorkTypeDeleteRequest** — `ids*` int64[]
- **WorkTypeResponse** — `id` int64, `name` string, `workCount` int64
- **WorkUpdateRequest** — `name` string, `type` string, `goal` string, `status` IN_PROGRESS/COMPLETED/ARCHIVED
