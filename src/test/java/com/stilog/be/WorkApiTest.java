package com.stilog.be;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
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
class WorkApiTest {

    private static final String LINK = "{\"name\":\"API 명세서\",\"url\":\"%s\",\"category\":\"REFERENCE\"}";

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
    void 작업을_링크와_함께_등록하고_상세를_조회한다() throws Exception {
        int id = createWork("로그인 API");

        send(get("/api/works/" + id), token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("로그인 API"))
                .andExpect(jsonPath("$.recentCheckpoint").isEmpty())
                .andExpect(jsonPath("$.previousCheckpoints.length()").value(0));
        send(get("/api/works/" + id + "/links"), token)
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].category").value("WORK"));
    }

    @Test
    void 필수값이_없거나_링크_주소가_잘못되면_400() throws Exception {
        json(post("/api/works"), token, "{\"name\":\"이름만\"}").andExpect(status().isBadRequest());
        json(post("/api/works"), token, """
                {"name":"작업","type":"공부","goal":"목표","links":[{"name":"나쁜 링크","url":"javascript:alert(1)"}]}
                """).andExpect(status().isBadRequest());
    }

    @Test
    void 목록은_최근_활동순으로_페이지를_나눈다() throws Exception {
        int first = createWork("작업 1");
        for (int i = 2; i <= 6; i++) {
            createWork("작업 " + i);
        }
        checkpoint(first, "QUICK", "진행", null).andExpect(status().isCreated());

        send(get("/api/works?size=5"), token)
                .andExpect(jsonPath("$.items.length()").value(5))
                .andExpect(jsonPath("$.items[0].name").value("작업 1"))
                .andExpect(jsonPath("$.items[1].name").value("작업 6"))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.totalCount").value(6));
        send(get("/api/works?page=2&size=5"), token)
                .andExpect(jsonPath("$.page").value(2))
                .andExpect(jsonPath("$.items.length()").value(1));
        send(get("/api/works"), token).andExpect(jsonPath("$.items.length()").value(6));
        send(get("/api/works/recent"), token).andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void 체크포인트를_남기면_상세와_목록에_반영된다() throws Exception {
        int workId = createWork("작업");
        for (int i = 1; i <= 5; i++) {
            checkpoint(workId, "STANDARD", "진행 " + i, "다음 " + i).andExpect(status().isCreated());
        }

        send(get("/api/works/" + workId), token)
                .andExpect(jsonPath("$.recentCheckpoint.progress").value("진행 5"))
                .andExpect(jsonPath("$.recentCheckpoint.thought").isEmpty())
                .andExpect(jsonPath("$.previousCheckpoints.length()").value(2))
                .andExpect(jsonPath("$.previousCheckpoints[0].progress").value("진행 4"));
        send(get("/api/works"), token)
                .andExpect(jsonPath("$.items[0].next").value("다음 5"))
                .andExpect(jsonPath("$.items[0].lastCheckpointAt").isNotEmpty());
        send(get("/api/works/" + workId + "/checkpoints?size=4"), token)
                .andExpect(jsonPath("$.items.length()").value(4))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void 모든_항목은_선택이지만_전부_비우면_400() throws Exception {
        int workId = createWork("작업");
        checkpoint(workId, "STANDARD", "", "다음").andExpect(status().isCreated());
        json(post("/api/works/" + workId + "/checkpoints"), token, "{\"kind\":\"QUICK\",\"memo\":\"메모만\"}")
                .andExpect(status().isCreated());
        checkpoint(workId, "DETAILED", " ", null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CHECKPOINT_EMPTY"));
    }

    @Test
    void 비워_둔_항목을_나중에_채우면_목록에도_반영된다() throws Exception {
        int workId = createWork("작업");
        int old = idOf(checkpoint(workId, "QUICK", "예전", null));
        int latest = idOf(checkpoint(workId, "QUICK", "최근", null));

        json(patch("/api/checkpoints/" + latest), token, "{\"decision\":\"DB 종류\",\"next\":\"테스트\"}")
                .andExpect(status().isOk());
        json(patch("/api/checkpoints/" + old), token, "{\"next\":\"지난 일\"}").andExpect(status().isOk());

        send(get("/api/checkpoints/" + latest), token)
                .andExpect(jsonPath("$.progress").value("최근"))
                .andExpect(jsonPath("$.decision").value("DB 종류"));
        send(get("/api/works"), token)
                .andExpect(jsonPath("$.items[0].lastProgress").value("최근"))
                .andExpect(jsonPath("$.items[0].next").value("테스트"));
    }

    @Test
    void 사용_중인_커스텀_유형은_삭제할_수_없다() throws Exception {
        int used = idOf(json(post("/api/work-types"), token, "{\"name\":\"문서화\"}"));
        json(post("/api/works"), token, "{\"name\":\"작업\",\"type\":\"문서화\",\"goal\":\"목표\"}")
                .andExpect(status().isCreated());

        send(delete("/api/work-types/" + used), token)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("WORK_TYPE_IN_USE"));
    }

    @Test
    void 링크를_추가하고_수정하고_삭제한다() throws Exception {
        int workId = createWork("작업");
        int id = idOf(json(post("/api/works/" + workId + "/links"), token, LINK.formatted("https://a.com"))
                .andExpect(status().isCreated()));

        json(patch("/api/links/" + id), token, LINK.formatted("https://b.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("https://b.com"));
        send(delete("/api/links/" + id), token).andExpect(status().isNoContent());
        send(get("/api/works/" + workId + "/links"), token).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void 다른_사람의_데이터에는_접근할_수_없다() throws Exception {
        int workId = createWork("작업");
        int checkpointId = idOf(checkpoint(workId, "QUICK", "진행", null));
        int linkId = idOf(json(post("/api/works/" + workId + "/links"), token, LINK.formatted("https://a.com")));
        String other = signup("other@email.com");

        send(get("/api/works/" + workId), other).andExpect(status().isNotFound());
        send(get("/api/works/" + workId + "/checkpoints"), other).andExpect(status().isNotFound());
        json(post("/api/works/" + workId + "/checkpoints"), other, "{\"kind\":\"QUICK\",\"progress\":\"침입\"}")
                .andExpect(status().isNotFound());
        send(get("/api/checkpoints/" + checkpointId), other).andExpect(status().isNotFound());
        json(patch("/api/checkpoints/" + checkpointId), other, "{\"decision\":\"침입\"}")
                .andExpect(status().isNotFound());
        send(get("/api/works/" + workId + "/links"), other).andExpect(status().isNotFound());
        json(patch("/api/links/" + linkId), other, LINK.formatted("https://b.com")).andExpect(status().isNotFound());
        send(delete("/api/links/" + linkId), other).andExpect(status().isNotFound());
        send(get("/api/works"), other).andExpect(jsonPath("$.totalCount").value(0));
    }

    @Test
    void 작업이_있어도_탈퇴할_수_있다() throws Exception {
        int workId = createWork("작업");
        checkpoint(workId, "QUICK", "진행", null);

        send(delete("/api/users/me"), token).andExpect(status().isNoContent());
        send(get("/api/works"), signup("me@email.com")).andExpect(jsonPath("$.totalCount").value(0));
    }

    @Test
    void 기본_유형은_내_직군이_맨_앞에_나온다() throws Exception {
        json(patch("/api/users/me"), token, "{\"nickname\":\"스틸\",\"job\":\"STUDENT\"}").andExpect(status().isOk());

        send(get("/api/work-types/defaults"), token)
                .andExpect(jsonPath("$.length()").value(6))
                .andExpect(jsonPath("$[0].job").value("STUDENT"))
                .andExpect(jsonPath("$[0].types[0]").value("과제"));
        json(post("/api/work-types"), token, "{\"name\":\"과제\"}").andExpect(status().isConflict());
        json(post("/api/work-types"), token, "{\"name\":\"버그 수정\"}").andExpect(status().isConflict());
    }

    private String signup(String email) throws Exception {
        String body = json(post("/api/auth/signup"), null, """
                {"name":"김스틸","email":"%s","password":"stilog123!","consents":{"terms":true,"privacy":true}}
                """.formatted(email)).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.<String>read(body, "$.accessToken");
    }

    private int createWork(String name) throws Exception {
        return idOf(json(post("/api/works"), token, """
                {"name":"%s","type":"공부","goal":"목표","links":[{"name":"GitHub","url":"https://github.com/"}]}
                """.formatted(name)).andExpect(status().isCreated()));
    }

    private ResultActions checkpoint(int workId, String kind, String progress, String next) throws Exception {
        String nextJson = next == null ? "null" : "\"" + next + "\"";
        return json(post("/api/works/" + workId + "/checkpoints"), token, """
                {"kind":"%s","progress":"%s","next":%s}
                """.formatted(kind, progress, nextJson));
    }

    private ResultActions json(MockHttpServletRequestBuilder request, String accessToken, String body)
            throws Exception {
        return send(request.contentType(MediaType.APPLICATION_JSON).content(body), accessToken);
    }

    /** 테스트 전체가 한 트랜잭션이라, 요청마다 DB에서 새로 읽도록 캐시를 비운다. */
    private ResultActions send(MockHttpServletRequestBuilder request, String accessToken) throws Exception {
        entityManager.flush();
        entityManager.clear();
        if (accessToken != null) {
            request.header("Authorization", "Bearer " + accessToken);
        }
        return mvc.perform(request);
    }

    private static int idOf(ResultActions result) throws Exception {
        return JsonPath.<Integer>read(result.andReturn().getResponse().getContentAsString(), "$.id");
    }
}
