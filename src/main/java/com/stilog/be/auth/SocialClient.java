package com.stilog.be.auth;

import com.stilog.be.global.error.ApiException;
import com.stilog.be.global.error.ErrorCode;
import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.JsonNode;

@Component
class SocialClient {
    record Profile(String identity, String name, String email) {}

    private final NimbusJwtDecoder apple = NimbusJwtDecoder
            .withJwkSetUri("https://appleid.apple.com/auth/keys").build();
    private final Environment env;
    private final RestClient http;

    SocialClient(Environment env) {
        this.env = env;
        apple.setJwtValidator(JwtValidators.createDefaultWithIssuer("https://appleid.apple.com"));
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(4)).build());
        factory.setReadTimeout(Duration.ofSeconds(6));
        http = RestClient.builder().requestFactory(factory).build();
    }

    private String config(SocialProvider provider, String key) {
        String value = env.getProperty(provider.name() + "_" + key);
        if (value == null || value.isBlank()) {
            throw new ApiException(ErrorCode.SOCIAL_DISABLED);
        }
        return value;
    }

    boolean enabled(SocialProvider provider) {
        return java.util.stream.Stream.of("CLIENT_ID", "CLIENT_SECRET", "REDIRECT_URI")
                .allMatch(k -> !env.getProperty(provider.name() + "_" + k, "").isBlank());
    }

    String authorize(SocialProvider provider, String state) {
        config(provider, "CLIENT_SECRET");
        return UriComponentsBuilder.fromUriString(provider.authorize)
                .queryParam("response_type", "code").queryParam("client_id", "{id}")
                .queryParam("redirect_uri", "{redirect}").queryParam("state", "{state}")
                .encode().buildAndExpand(config(provider, "CLIENT_ID"), config(provider, "REDIRECT_URI"), state)
                .toUriString();
    }

    Profile exchange(SocialProvider provider, String code, String state) {
        var form = new LinkedMultiValueMap<String, String>();
        form.add("grant_type", "authorization_code");
        form.add("client_id", config(provider, "CLIENT_ID"));
        form.add("client_secret", config(provider, "CLIENT_SECRET"));
        form.add("redirect_uri", config(provider, "REDIRECT_URI"));
        form.add("code", code);
        if (provider == SocialProvider.NAVER) {
            form.add("state", state);
        }
        try {
            JsonNode token = http.post().uri(provider.token).contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form).retrieve().body(JsonNode.class);
            if (provider == SocialProvider.APPLE) {
                String raw = field(token, "id_token");
                if (raw == null) throw new ApiException(ErrorCode.SOCIAL_INVALID);
                var jwt = apple.decode(raw);
                if (jwt.getAudience() == null || !jwt.getAudience().contains(config(provider, "CLIENT_ID"))
                        || jwt.getExpiresAt() == null || jwt.getSubject() == null || jwt.getSubject().isBlank()) {
                    throw new ApiException(ErrorCode.SOCIAL_INVALID);
                }
                return new Profile(AuthService.hash("APPLE:" + jwt.getSubject()), null,
                        Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified")) ? jwt.getClaimAsString("email") : null);
            }
            String access = field(token, "access_token");
            if (access == null) {
                throw new ApiException(ErrorCode.SOCIAL_INVALID);
            }
            JsonNode response = http.get().uri(provider.profile).headers(h -> h.setBearerAuth(access))
                    .retrieve().body(JsonNode.class);
            return parse(provider, response);
        } catch (RestClientException | JwtException ex) {
            throw new ApiException(ErrorCode.SOCIAL_FAILED);
        }
    }

    static Profile parse(SocialProvider provider, JsonNode response) {
        if (response == null) {
            throw new ApiException(ErrorCode.SOCIAL_FAILED);
        }
        boolean kakao = provider == SocialProvider.KAKAO;
        JsonNode account = response.path(kakao ? "kakao_account" : "response");
        String id = field(kakao ? response : account, "id");
        if (id == null || (!kakao && !"00".equals(field(response, "resultcode")))) {
            throw new ApiException(ErrorCode.SOCIAL_FAILED);
        }
        String email = field(account, "email");
        if (kakao && !account.path("is_email_verified").asBoolean(false)) {
            email = null;
        }
        return new Profile(AuthService.hash(provider.name() + ":" + id), field(account, "name"), email);
    }

    private static String field(JsonNode obj, String key) {
        if (obj == null || !obj.hasNonNull(key)) return null;
        String value = obj.path(key).asString();
        return value.isBlank() ? null : value;
    }
}
