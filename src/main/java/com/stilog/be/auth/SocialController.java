package com.stilog.be.auth;


import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.Arrays;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/social")
@Tag(name = "소셜 로그인")
public class SocialController {
    public record Start(String authorizationUrl, String verifier) {}
    public record Callback(@NotBlank @Size(max=2048) String code,
                           @NotBlank @Size(max=43) String state, @NotBlank @Size(max=43) String verifier) {}
    public record Result(boolean signupRequired, TokenResponse tokens, String signupToken, String name, String email) {}
    public record Registration(@NotBlank @Size(max=43) String signupToken, @NotBlank @Size(max=50) String name,
                               @NotBlank @Email @Size(max=255) String email, @Valid @NotNull SignupRequest.Consents consents) {}

    private final SocialClient client;
    private final SocialTickets tickets;
    private final AuthService auth;

    SocialController(SocialClient client, SocialTickets tickets, AuthService auth) {
        this.client = client;
        this.tickets = tickets;
        this.auth = auth;
    }

    @GetMapping("/providers")
    public List<SocialProvider> providers() {
        return Arrays.stream(SocialProvider.values()).filter(client::enabled).toList();
    }

    @PostMapping("/{provider}/start")
    public Start start(@PathVariable SocialProvider provider) {
        String state = tickets.generate();
        String verifier = tickets.generate();
        String url = client.authorize(provider, state);
        tickets.save(provider + ":" + state + ":" + verifier, null);
        return new Start(url, verifier);
    }

    @PostMapping("/{provider}/callback")
    public Result callback(@PathVariable SocialProvider provider, @Valid @RequestBody Callback body) {
        tickets.consume(provider + ":" + body.state() + ":" + body.verifier());
        var profile = client.exchange(provider, body.code(), body.state());
        return auth.socialLogin(profile);
    }

    @PostMapping("/signup")
    public TokenResponse signup(@Valid @RequestBody Registration body) {
        return auth.socialSignup(body);
    }
}
