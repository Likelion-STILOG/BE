package com.stilog.be.auth;

import com.stilog.be.global.error.ApiException;
import com.stilog.be.global.error.ErrorCode;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class SocialTickets {
    private final EntityManager em;
    private final SecureRandom random = new SecureRandom();

    SocialTickets(EntityManager em) {
        this.em = em;
    }

    String generate() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @Transactional
    public void save(String key, String identity) {
        em.createQuery("delete from SocialTicket t where t.expiresAt <= :now")
                .setParameter("now", Instant.now()).executeUpdate();
        em.persist(new SocialTicket(key, identity));
    }

    @Transactional
    public String consume(String key) {
        var ticket = em.find(SocialTicket.class, AuthService.hash(key), LockModeType.PESSIMISTIC_WRITE);
        if (ticket == null || ticket.expired()) throw new ApiException(ErrorCode.SOCIAL_INVALID);
        em.remove(ticket);
        return ticket.identity();
    }
}
