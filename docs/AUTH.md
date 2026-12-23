# 로그인 및 토큰 사용법

[전체 API](API.md) · [인증과 토큰](AUTH.md) · [소셜 로그인](../SOCIAL_LOGIN.md) · [연동 변경 사항](../MVP_API.md) · [OpenAPI JSON](openapi.json)

## 이메일 회원가입과 로그인

1. POST /api/auth/signup 또는 POST /api/auth/login 호출 시 서버가 토큰을 발급한다. 로그인은 아래 예시의 email과 password만 전송한다. 회원가입 직후 재로그인할 필요가 없다.

```json
{"name":"김스틸","email":"example@example.org","password":"Example123!","consents":{"terms":true,"privacy":true}}
```

2. 응답 예시에서 두 토큰은 사용자별로 발급되며 실제 값을 공유하거나 소스에 포함하지 않는다.

```json
{"accessToken":"<access>","refreshToken":"<refresh>","onboarded":false}
```

3. 인증 요청은 `Authorization: Bearer <accessToken>` 헤더를 사용한다. Swagger Authorize에는 액세스 토큰 값만 넣는다. onboarded가 false이면 PATCH /api/users/me 에 `{"nickname":"스틸","job":"STUDENT"}`를 보내고 응답의 onboarded를 확인한다.
4. POST /api/works 에 `{"name":"발표 준비","type":"과제","goal":"초안 완성"}`을 보낸다. type은 기본 유형이나 본인 커스텀 유형으로 지정한다. 응답 id가 workId다.
5. POST /api/works/{workId}/checkpoints 에 `{"kind":"QUICK","progress":"목차 작성"}`을 보낸다. 작업과 기록 생성 시 저장 시도마다 UUID를 Idempotency-Key 헤더에 넣고 동일 요청을 재시도할 때만 재사용한다. 생략하면 중복 방지가 적용되지 않는다.

## 토큰과 오류 처리

- 액세스 30분, 리프레시 14일. 보호 API의 401은 POST /api/auth/refresh 에 `{"refreshToken":"<refresh>"}`를 보내고 두 토큰을 함께 교체한 뒤 한 번만 재시도한다. 동시 갱신은 하나로 합친다. 갱신 실패 시 다시 로그인한다. 로그인 자체의 401은 갱신하지 않는다.
- POST /api/auth/logout 에도 같은 형식으로 현재 기기의 최신 refreshToken을 보낸다. 204 성공 후 해당 기기 토큰을 지운다. 204는 본문이 없다.
- 403 ONBOARDING_REQUIRED는 온보딩으로 이동한다. 400은 입력 오류, 404는 없거나 접근할 수 없는 자료, 409는 중복 또는 사용 중인 항목이다. 오류 응답의 code와 message를 확인한다.
- 목록 page는 1부터, size 기본 10, 최대 50이다. 소셜 providers가 빈 배열이면 이메일 로그인만 사용한다.
