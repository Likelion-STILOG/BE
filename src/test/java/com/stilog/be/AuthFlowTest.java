package com.stilog.be;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthFlowTest {

    private static final String PASSWORD = "stilog123!";

    @Autowired
    WebApplicationContext context;

    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void 가입하고_받은_토큰으로_내_프로필을_조회한다() throws Exception {
        String body = signup("Still@Email.com", PASSWORD, true)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.onboarded").value(false))
                .andReturn().getResponse().getContentAsString();

        mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + JsonPath.read(body, "$.accessToken")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("still@email.com"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void 토큰이_없거나_잘못되면_401() throws Exception {
        mvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        mvc.perform(get("/api/users/me").header("Authorization", "Bearer wrong"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 이메일이_중복되면_409() throws Exception {
        signup("a@email.com", PASSWORD, true).andExpect(status().isCreated());
        signup("A@email.com", PASSWORD, true)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_DUPLICATED"));
    }

    @Test
    void 이메일_중복을_미리_확인한다() throws Exception {
        signup("a@email.com", PASSWORD, true);
        postJson("/api/auth/check-email", "{\"email\":\"A@email.com\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));
        postJson("/api/auth/check-email", "{\"email\":\"b@email.com\"}")
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void 비밀번호_규칙이나_약관_동의를_어기면_400() throws Exception {
        signup("a@email.com", "onlyletters", true).andExpect(status().isBadRequest());
        signup("a@email.com", PASSWORD, false)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }

    @Test
    void 비밀번호가_틀리면_로그인할_수_없다() throws Exception {
        signup("a@email.com", PASSWORD, true);
        login("a@email.com", PASSWORD).andExpect(status().isOk());
        login("a@email.com", "wrong123!")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("LOGIN_FAILED"));
    }

    @Test
    void 재발급하면_이전_리프레시_토큰은_쓸_수_없다() throws Exception {
        String first = refreshTokenOf(signup("a@email.com", PASSWORD, true));
        String second = refreshTokenOf(sendToken("/api/auth/refresh", first).andExpect(status().isOk()));

        sendToken("/api/auth/refresh", first).andExpect(status().isUnauthorized());
        sendToken("/api/auth/logout", second).andExpect(status().isNoContent());
        sendToken("/api/auth/refresh", second).andExpect(status().isUnauthorized());
    }

    @Test
    void 스웨거_문서가_로그인_없이_열린다() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/auth/signup']").exists());
    }

    private ResultActions signup(String email, String password, boolean agreed) throws Exception {
        return postJson("/api/auth/signup", """
                {"name":"김스틸","email":"%s","password":"%s","consents":{"terms":%s,"privacy":true}}
                """.formatted(email, password, agreed));
    }

    private ResultActions login(String email, String password) throws Exception {
        return postJson("/api/auth/login", """
                {"email":"%s","password":"%s"}
                """.formatted(email, password));
    }

    private ResultActions sendToken(String path, String refreshToken) throws Exception {
        return postJson(path, "{\"refreshToken\":\"" + refreshToken + "\"}");
    }

    private ResultActions postJson(String path, String json) throws Exception {
        return mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static String refreshTokenOf(ResultActions result) throws Exception {
        return JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.refreshToken");
    }

    @Test
    void 로그아웃한_기기의_세션만_종료한다() throws Exception {
        String a = signup("devices@email.com", PASSWORD, true).andReturn().getResponse().getContentAsString();
        String b = login("devices@email.com", PASSWORD).andReturn().getResponse().getContentAsString();
        String first = "Bearer " + JsonPath.read(a, "$.accessToken");
        String second = "Bearer " + JsonPath.read(b, "$.accessToken");
        mvc.perform(get("/api/works").header("Authorization", first)).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ONBOARDING_REQUIRED"));
        sendToken("/api/auth/logout", JsonPath.read(a, "$.refreshToken")).andExpect(status().isNoContent());
        mvc.perform(get("/api/users/me").header("Authorization", first)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users/me").header("Authorization", second)).andExpect(status().isOk());
        sendToken("/api/auth/refresh", JsonPath.read(b, "$.refreshToken")).andExpect(status().isOk());
    }
}
