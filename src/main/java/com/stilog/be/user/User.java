package com.stilog.be.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(unique = true, length = 64)
    private String socialId;

    public static User social(String socialId, String email, String name) {
        User user = new User(email, "!", name, Instant.now());
        user.socialId = socialId;
        return user;
    }

    public boolean isSocial() {
        return socialId != null;
    }

    /** BCrypt 해시. 원문 비밀번호는 저장하지 않는다. */
    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(length = 30)
    private String nickname;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Job job;

    @Column(length = 500)
    private String avatarUrl;

    @Column(nullable = false)
    private Instant termsAgreedAt;

    @Column(nullable = false)
    private Instant privacyAgreedAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    protected User() {
    }

    public User(String email, String encodedPassword, String name, Instant agreedAt) {
        this.email = email;
        this.password = encodedPassword;
        this.name = name;
        this.termsAgreedAt = agreedAt;
        this.privacyAgreedAt = agreedAt;
    }

    /** 닉네임과 직군을 모두 입력했으면 온보딩을 마친 것으로 본다. */
    public boolean isOnboarded() {
        return nickname != null && job != null;
    }

    public void updateProfile(String nickname, Job job) {
        this.nickname = nickname;
        this.job = job;
    }

    /** null이면 기본 이미지를 사용한다. */
    public void changeAvatar(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getName() {
        return name;
    }

    public String getNickname() {
        return nickname;
    }

    public Job getJob() {
        return job;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }
}
