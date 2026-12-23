package com.stilog.be;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import java.net.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class MemberApiTest {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 1, 2, 3};

    @Autowired
    WebApplicationContext context;

    @Autowired
    EntityManager entityManager;

    MockMvc mvc;
    String token;

    @BeforeEach
    void setUp() throws Exception {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        token = signup("me@email.com");
    }

    @Test
    void 프로필을_저장하면_온보딩이_완료된다() throws Exception {
        json(patch("/api/users/me"), token, "{\"nickname\":\" 스틸 \",\"job\":\"DEVELOPER\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nickname").value("스틸"))
                .andExpect(jsonPath("$.job").value("DEVELOPER"))
                .andExpect(jsonPath("$.onboarded").value(true));

        login("me@email.com")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.onboarded").value(true));
    }

    @Test
    void 닉네임이_비었거나_직군이_잘못되면_400() throws Exception {
        json(patch("/api/users/me"), token, "{\"nickname\":\" \",\"job\":\"DEVELOPER\"}")
                .andExpect(status().isBadRequest());
        json(patch("/api/users/me"), token, "{\"nickname\":\"스틸\",\"job\":\"개발자\"}")
                .andExpect(status().isBadRequest());
    }

    @Test
    void 커스텀_유형을_추가하고_삭제한다() throws Exception {
        json(patch("/api/users/me"), token, "{\"nickname\":\"테스트\",\"job\":\"STUDENT\"}").andExpect(status().isOk());
        int id = JsonPath.<Integer>read(bodyOf(addType(token, "문서화").andExpect(status().isCreated())), "$.id");
        addType(token, "문서화").andExpect(status().isConflict());
        addType(token, "문서 작성").andExpect(status().isConflict());

        String other = signup("other@email.com");
        json(patch("/api/users/me"), other, "{\"nickname\":\"테스트\",\"job\":\"STUDENT\"}").andExpect(status().isOk());
        send(delete("/api/work-types/" + id), other).andExpect(status().isNotFound());
        send(get("/api/work-types"), other).andExpect(jsonPath("$.length()").value(0));

        send(get("/api/work-types"), token).andExpect(jsonPath("$[0].name").value("문서화"));
        send(delete("/api/work-types/" + id), token).andExpect(status().isNoContent());
        send(get("/api/work-types"), token).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void 사진을_올리고_교체하고_지운다() throws Exception {
        String first = avatarPath(upload(PNG).andExpect(status().isOk()));
        send(get(first), null)
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(content().bytes(PNG));

        String second = avatarPath(upload(PNG).andExpect(status().isOk()));
        send(get(first), null).andExpect(status().isNotFound());
        send(get(second), null).andExpect(status().isOk());

        send(delete("/api/users/me/avatar"), token).andExpect(status().isNoContent());
        send(get(second), null).andExpect(status().isNotFound());
        send(get("/api/users/me"), token).andExpect(jsonPath("$.avatarUrl").isEmpty());
    }

    @Test
    void 이미지가_아닌_파일은_거절한다() throws Exception {
        upload("<svg></svg>".getBytes())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_IMAGE"));
    }

    @Test
    void 탈퇴하면_데이터가_지워지고_같은_이메일로_다시_가입할_수_있다() throws Exception {
        json(patch("/api/users/me"), token, "{\"nickname\":\"테스트\",\"job\":\"STUDENT\"}").andExpect(status().isOk());
        addType(token, "문서화");
        upload(PNG);

        send(delete("/api/users/me"), token).andExpect(status().isNoContent());

        send(get("/api/users/me"), token).andExpect(status().isUnauthorized());
        login("me@email.com").andExpect(status().isUnauthorized());
        String newToken = signup("me@email.com");
        send(get("/api/work-types"), newToken).andExpect(status().isForbidden());
    }

    private String signup(String email) throws Exception {
        String body = bodyOf(json(post("/api/auth/signup"), null, """
                {"name":"김스틸","email":"%s","password":"stilog123!","consents":{"terms":true,"privacy":true}}
                """.formatted(email)).andExpect(status().isCreated()));
        return JsonPath.<String>read(body, "$.accessToken");
    }

    private ResultActions login(String email) throws Exception {
        return json(post("/api/auth/login"), null, """
                {"email":"%s","password":"stilog123!"}
                """.formatted(email));
    }

    private ResultActions addType(String accessToken, String name) throws Exception {
        return json(post("/api/work-types"), accessToken, "{\"name\":\"" + name + "\"}");
    }

    private ResultActions upload(byte[] data) throws Exception {
        clear();
        return mvc.perform(multipart(HttpMethod.PUT, "/api/users/me/avatar")
                .file(new MockMultipartFile("file", "avatar.png", "image/png", data))
                .header("Authorization", "Bearer " + token));
    }

    private ResultActions json(MockHttpServletRequestBuilder request, String accessToken, String body)
            throws Exception {
        return send(request.contentType(MediaType.APPLICATION_JSON).content(body), accessToken);
    }

    private ResultActions send(org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder<?> request, String accessToken) throws Exception {
        clear();
        if (accessToken != null) {
            request.header("Authorization", "Bearer " + accessToken);
        }
        return mvc.perform(request);
    }

    /** 테스트 전체가 한 트랜잭션이라, 요청마다 DB에서 새로 읽도록 캐시를 비운다. */
    private void clear() {
        entityManager.flush();
        entityManager.clear();
    }

    private static String avatarPath(ResultActions result) throws Exception {
        return URI.create(JsonPath.<String>read(bodyOf(result), "$.avatarUrl")).getPath();
    }

    private static String bodyOf(ResultActions result) throws Exception {
        return result.andReturn().getResponse().getContentAsString();
    }

    @Test
    void 프로필과_사진을_함께_저장한다() throws Exception {
        var profile = new org.springframework.mock.web.MockMultipartFile("profile", "", "application/json",
                "{\"nickname\":\"수빈\",\"job\":\"STUDENT\"}".getBytes());
        var request = org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .multipart(org.springframework.http.HttpMethod.PATCH, "/api/users/me/profile")
                .file(profile).file("file", PNG);
        send(request, token).andExpect(status().isOk()).andExpect(jsonPath("$.avatarUrl").isNotEmpty())
                .andExpect(jsonPath("$.nickname").value("수빈"));
    }
}
