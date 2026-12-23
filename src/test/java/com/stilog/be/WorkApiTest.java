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
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.springframework.test.context.transaction.TestTransaction;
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

    private static final String WORK = """
            {"name":"작업","type":"과제","goal":"목표"}
            """;

    @Test
    void 작업_재시도는_계정별로_한번만_저장한다() throws Exception {
        String url = "/api/works";
        int id = idOf(json(post(url).header("Idempotency-Key", "same"), token, WORK));
        json(post(url).header("Idempotency-Key", "same"), token, WORK)
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(id));
        json(post(url).header("Idempotency-Key", "same"), token, WORK.replace("목표", "변경"))
                .andExpect(status().isConflict());
        json(post(url).header("Idempotency-Key", "bad key"), token, WORK)
                .andExpect(status().isBadRequest());
        json(post(url).header("Idempotency-Key", "same"), signup("other@email.com"), WORK)
                .andExpect(status().isCreated());
        send(get(url), token).andExpect(jsonPath("$.items.length()").value(1));
    }

    @Test
    void 체크포인트_재시도는_작업별로_한번만_저장한다() throws Exception {
        String url = "/api/works/" + createWork("첫 작업") + "/checkpoints";
        String body = """
                {"kind":"QUICK","progress":"초안"}
                """;
        int id = idOf(json(post(url).header("Idempotency-Key", "save"), token, body));
        json(post(url).header("Idempotency-Key", "save"), token, body)
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(id));
        json(post(url).header("Idempotency-Key", "save"), token, body.replace("초안", "완료"))
                .andExpect(status().isConflict());
        send(get(url), token).andExpect(jsonPath("$.items.length()").value(1));
        json(post("/api/works/" + createWork("두번째") + "/checkpoints")
                .header("Idempotency-Key", "save"), token, body).andExpect(status().isCreated());
    }

    @Test
    void 다른_사용자의_커스텀_유형은_거절한다() throws Exception {
        json(post("/api/work-types"), signup("other@email.com"), """
                {"name":"내 유형"}
                """).andExpect(status().isCreated());
        json(post("/api/works"), token, WORK.replace("과제", "내 유형"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 동시에_같은_요청이_와도_하나만_생성한다() throws Exception {
        TestTransaction.flagForCommit();
        TestTransaction.end();
        try {
            int workId = concurrentPost("/api/works", WORK);
            String url = "/api/works/" + workId + "/checkpoints";
            concurrentPost(url, """
                    {"kind":"QUICK","progress":"초안"}
                    """);
            for (String path : new String[]{"/api/works", url}) {
                mvc.perform(get(path).header("Authorization", "Bearer " + token))
                        .andExpect(jsonPath("$.totalCount").value(1));
            }
        } finally {
            mvc.perform(delete("/api/users/me").header("Authorization", "Bearer " + token))
                    .andExpect(status().isNoContent());
        }
    }

    private int concurrentPost(String url, String body) throws Exception {
        var pool = Executors.newFixedThreadPool(2);
        var start = new CyclicBarrier(2);
        Callable<Integer> save = () -> {
            start.await(5, TimeUnit.SECONDS);
            return idOf(mvc.perform(post(url).header("Authorization", "Bearer " + token)
                    .header("Idempotency-Key", "concurrent").contentType(MediaType.APPLICATION_JSON)
                    .content(body)).andExpect(status().isCreated()));
        };
        try {
            var first = pool.submit(save);
            var second = pool.submit(save);
            int id = first.get(10, TimeUnit.SECONDS);
            org.junit.jupiter.api.Assertions.assertEquals(id, second.get(10, TimeUnit.SECONDS));
            return id;
        } finally {
            pool.shutdownNow();
        }
    }

    private int addType(String owner, String name) throws Exception {
        return idOf(json(post("/api/work-types"), owner, """
                {"name":"%s"}
                """.formatted(name)).andExpect(status().isCreated()));
    }

    private ResultActions deleteTypes(int... ids) throws Exception {
        return json(post("/api/work-types/batch-delete"), token, """
                {"ids":%s}
                """.formatted(java.util.Arrays.toString(ids)));
    }

    @Test
    void 사용하지_않는_유형을_한번에_삭제한다() throws Exception {
        int first = addType(token, "일지");
        int second = addType(token, "번역");
        deleteTypes().andExpect(status().isBadRequest());
        deleteTypes(first, second).andExpect(status().isNoContent());
        send(get("/api/work-types"), token).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void 사용중인_유형이_포함되면_모두_유지하고_본인_작업만_집계한다() throws Exception {
        int free = addType(token, "일지");
        int used = addType(token, "번역");
        String other = signup("other@email.com");
        addType(other, "번역");
        for (String owner : new String[]{token, token, other}) {
            json(post("/api/works"), owner, WORK.replace("과제", "번역")).andExpect(status().isCreated());
        }
        deleteTypes(free, used).andExpect(status().isConflict());
        send(get("/api/work-types"), token).andExpect(jsonPath("$[0].workCount").value(0))
                .andExpect(jsonPath("$[1].workCount").value(2));
    }

    @Test
    void 타인의_유형이_섞이면_내_유형도_삭제하지_않는다() throws Exception {
        int mine = addType(token, "일지");
        String other = signup("other@email.com");
        int theirs = addType(other, "번역");
        deleteTypes(mine, theirs).andExpect(status().isNotFound());
        send(get("/api/work-types"), token).andExpect(jsonPath("$[0].id").value(mine));
        send(get("/api/work-types"), other).andExpect(jsonPath("$[0].id").value(theirs));
    }

    private String signup(String email) throws Exception {
        String body = json(post("/api/auth/signup"), null, """
                {"name":"김스틸","email":"%s","password":"stilog123!","consents":{"terms":true,"privacy":true}}
                """.formatted(email)).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String access = JsonPath.read(body, "$.accessToken");
        json(patch("/api/users/me"), access, "{\"nickname\":\"테스트\",\"job\":\"STUDENT\"}").andExpect(status().isOk());
        return access;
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
    private ResultActions send(org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder<?> request, String accessToken) throws Exception {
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

    @Test
    void 작업_수정과_상태_변경은_같은_이름을_허용하고_본인만_가능하다() throws Exception {
        int id = createWork("이전");
        createWork("새 이름");
        String url = "/api/works/" + id;
        String other = signup("other@email.com");
        String body = """
                {"name":"새 이름","type":"과제","goal":"완성","status":"COMPLETED"}
                """;
        json(patch(url), other, body).andExpect(status().isNotFound());
        send(delete(url), other).andExpect(status().isNotFound());
        json(patch(url), token, body).andExpect(status().isOk()).andExpect(jsonPath("$.goal").value("완성"));
        send(get(url), token).andExpect(jsonPath("$.status").value("COMPLETED"));
        json(patch(url), token, "{\"status\":\"ARCHIVED\"}").andExpect(jsonPath("$.name").value("새 이름"));
        send(get("/api/works/recent"), token).andExpect(jsonPath("$[1].status").value("ARCHIVED"));
        json(patch(url), token, "{\"goal\":\" \"}").andExpect(status().isBadRequest());
    }

    @Test
    void 작업_삭제시_자료와_기록만_삭제하고_커스텀_유형은_유지한다() throws Exception {
        addType(token, "번역");
        int id = createWork("책");
        String url = "/api/works/" + id;
        json(patch(url), token, "{\"type\":\"번역\"}").andExpect(status().isOk());
        int cp = idOf(checkpoint(id, "QUICK", "원고", null));
        int link = idOf(json(post(url + "/links"), token, LINK.formatted("https://example.org")));
        send(get(url + "/links"), token).andExpect(jsonPath("$[0].id").value(link));
        int file = idOf(uploadFile(url, "%PDF-1.7").andExpect(status().isCreated()));
        send(get(url + "/files"), token).andExpect(jsonPath("$[0].id").value(file));
        send(delete(url), token).andExpect(status().isNoContent());
        send(get("/api/checkpoints/" + cp), token).andExpect(status().isNotFound());
        send(delete("/api/links/" + link), token).andExpect(status().isNotFound());
        send(get("/api/files/" + file), token).andExpect(status().isNotFound());
        send(get("/api/work-types"), token).andExpect(jsonPath("$[0].workCount").value(0));
    }

    private ResultActions uploadFile(String url, String data) throws Exception {
        return send(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart(url + "/files")
                .file(new org.springframework.mock.web.MockMultipartFile("file", "test.pdf", "application/pdf", data.getBytes())), token);
    }

    @Test
    void 첨부_파일은_소유자만_조회_삭제한다() throws Exception {
        String url = "/api/works/" + createWork("자료");
        uploadFile(url, "invalid").andExpect(status().isBadRequest());
        String path = "/api/files/" + idOf(uploadFile(url, "%PDF-1.7"));
        String other = signup("other@email.com");
        send(get(path), other).andExpect(status().isNotFound());
        send(delete(path), other).andExpect(status().isNotFound());
        send(get(path), token).andExpect(status().isOk());
        send(delete(path), token).andExpect(status().isNoContent());
    }
}
