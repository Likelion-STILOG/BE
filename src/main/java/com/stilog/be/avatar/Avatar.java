package com.stilog.be.avatar;

import com.stilog.be.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.UUID;

/** 배포를 간단하게 하려고 별도 파일 저장소 대신 DB에 사진을 저장한다. */
@Entity
@Table(name = "avatars")
public class Avatar {

    public static final int MAX_BYTES = 5 * 1024 * 1024;

    /** 주소를 추측할 수 없도록 무작위 값을 쓴다. */
    @Id
    @Column(length = 36)
    private String id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false, length = 20)
    private String contentType;

    @Lob
    @Column(nullable = false, length = MAX_BYTES)
    private byte[] data;

    protected Avatar() {
    }

    public Avatar(User user, String contentType, byte[] data) {
        this.id = UUID.randomUUID().toString();
        this.user = user;
        this.contentType = contentType;
        this.data = data;
    }

    public String getId() {
        return id;
    }

    public String getContentType() {
        return contentType;
    }

    public byte[] getData() {
        return data;
    }
}
