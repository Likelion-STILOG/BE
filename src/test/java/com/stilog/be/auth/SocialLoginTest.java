package com.stilog.be.auth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@ActiveProfiles("test")
class SocialLoginTest {
    @MockitoBean SocialClient client;
    @Autowired WebApplicationContext context;
    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    String send(String path, String json, int expected) throws Exception {
        return mvc.perform(post("/api/auth/" + path).contentType("application/json").content(json))
                .andExpect(status().is(expected)).andReturn().getResponse().getContentAsString();
    }

    String login(SocialProvider provider) throws Exception {
        String path = "social/" + provider;
        when(client.authorize(eq(provider), anyString())).thenAnswer(i -> i.getArgument(1));
        String start = send(path + "/start", "{}", 200);
        String state = JsonPath.read(start, "$.authorizationUrl");
        String verifier = JsonPath.read(start, "$.verifier");
        String body = """
                {"code":"ok","state":"%s","verifier":"%s"}
                """.formatted(state, verifier);
        send(path + "/callback", body.replace(verifier, "invalid"), 400);
        String result = send(path + "/callback", body, 200);
        send(path + "/callback", body, 400);
        return result;
    }

    @ParameterizedTest
    @EnumSource(SocialProvider.class)
    void signupAndReturn(SocialProvider provider) throws Exception {
        String id = UUID.randomUUID().toString();
        when(client.exchange(eq(provider), eq("ok"), anyString()))
                .thenReturn(new SocialClient.Profile(id, null, null));
        String result = login(provider);
        assertEquals(Boolean.TRUE, JsonPath.read(result, "$.signupRequired"));
        String token = JsonPath.read(result, "$.signupToken");
        String signup = """
                {"signupToken":"%s","email":"%s@example.org","name":"test","consents":{"terms":true,"privacy":true}}
                """.formatted(token, id);
        send("social/signup", signup.replace("true", "false"), 400);
        assertNotNull((String) JsonPath.read(send("social/signup", signup, 200), "$.accessToken"));
        send("social/signup", signup, 400);
        String returning = login(provider);
        assertEquals(Boolean.FALSE, JsonPath.read(returning, "$.signupRequired"));
        assertNotNull((String) JsonPath.read(returning, "$.tokens.refreshToken"));
        send("login", """
                {"email":"%s@example.org","password":"password123!"}
                """.formatted(id), 401);
    }

    @Test
    void providerIdsAreDistinct() {
        var json = JsonMapper.builder().build();
        var kakao = SocialClient.parse(SocialProvider.KAKAO, json.readTree("""
                {"id":123,"kakao_account":{"email":"hidden@example.org","is_email_verified":false}}
                """));
        var naver = SocialClient.parse(SocialProvider.NAVER, json.readTree("""
                {"resultcode":"00","response":{"id":"123","name":"test"}}
                """));
        assertNull(kakao.email());
        assertEquals("test", naver.name());
        assertNotEquals(kakao.identity(), naver.identity());
    }
}
