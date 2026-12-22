package com.stilog.be.auth;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.Instant;

@Entity
class SocialTicket {
    @Id
    private String digest;
    private String identityHash;
    private Instant expiresAt;

    protected SocialTicket() {}

    SocialTicket(String key, String identityHash) {
        this.digest = AuthService.hash(key);
        this.identityHash = identityHash;
        this.expiresAt = Instant.now().plusSeconds(600);
    }

    boolean expired() {
        return !expiresAt.isAfter(Instant.now());
    }

    String identity() {
        return identityHash;
    }
}
