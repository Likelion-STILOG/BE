# 프론트 연동 변경 사항

- 소셜 로그인은 KAKAO, NAVER만 지원한다. 이메일 누락 시 가입 화면에서 입력받는다.
- 이전 버전의 액세스 토큰은 세션 ID가 없어 401이 발생한다. 보관한 refreshToken으로 한 번 재발급하고 기기별 토큰 쌍을 함께 교체한다. 재발급 시 같은 기기의 이전 액세스 토큰은 만료된다. 로그아웃할 때 해당 기기의 최신 refreshToken만 전송한다.
- 403 ONBOARDING_REQUIRED 응답은 온보딩으로 이동한다. 내 프로필과 사진, 인증 API는 온보딩 전에도 사용할 수 있다.
- PATCH /api/works/{workId} 에 name, type, goal, status 중 바꿀 필드만 JSON으로 전송한다. status 값은 IN_PROGRESS(기본), COMPLETED, ARCHIVED이다. 목록과 상세 모두 상태를 제공하며 보관해도 목록에 남는다. 작업 수정과 과거 기록 보완은 최근 순서를 변경하지 않는다.
- DELETE /api/works/{workId} 는 체크포인트, 링크, 첨부도 함께 삭제한다. 커스텀 유형은 유지한다.
- 링크는 최신 등록순이다. WORK와 REFERENCE는 표시용 분류다.
- GET /api/works/{workId}/files 로 파일 목록을 받고 같은 경로에 POST multipart/form-data의 file로 한 개씩 등록한다. JPG, PNG, PDF 각 5MiB 이하. GET 또는 DELETE /api/files/{id} 로 내려받거나 삭제한다. 다운로드에도 Bearer 인증이 필요하다.
- 프로필 사진은 로컬에서 미리 보고 취소 시 요청을 보내지 않는다. 저장 시 PATCH /api/users/me/profile 에 multipart/form-data로 profile(application/json Blob, nickname과 job 필수), file(선택)을 전송한다. 기본 이미지로 변경하려면 file 없이 ?removeAvatar=true 를 사용한다. 기존 사진 단독 PUT, DELETE는 즉시 반영되므로 미리보기에 사용하지 않는다.
