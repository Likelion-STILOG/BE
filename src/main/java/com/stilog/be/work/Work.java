package com.stilog.be.work;

import com.stilog.be.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import com.stilog.be.global.CreationKey;
import jakarta.persistence.Embedded;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "works", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "request_key"}))
public class Work {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
    private CreationKey creationKey;

    void setCreationKey(CreationKey creationKey) {
        this.creationKey = creationKey;
    }

    CreationKey getCreationKey() {
        return creationKey;
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 100)
    private String name;

    /** 유형 이름. 커스텀 유형을 지워도 작업에는 그대로 남도록 문자열로 저장한다. */
    @Column(nullable = false, length = 30)
    private String type;

    @Column(nullable = false, length = 500)
    private String goal;

    @Column(nullable = false)
    private Instant createdAt;

    /** 목록 정렬 기준. 작업을 등록하거나 체크포인트를 남기면 갱신된다. */
    @Column(nullable = false)
    private Instant lastActivityAt;

    /** 목록에서 체크포인트를 다시 조회하지 않도록 마지막 기록을 함께 저장한다. */
    private Instant lastCheckpointAt;

    @Column(length = 2000)
    private String lastProgress;

    @Column(length = 2000)
    private String nextAction;

    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private WorkStatus status = WorkStatus.IN_PROGRESS;

    public WorkStatus getStatus() {
        return status == null ? WorkStatus.IN_PROGRESS : status;
    }

    void update(WorkUpdateRequest request) {
        if (request.name() != null) name = request.name().trim();
        if (request.type() != null) type = request.type().trim();
        if (request.goal() != null) goal = request.goal().trim();
        if (request.status() != null) status = request.status();
    }

    protected Work() {
    }

    public Work(User user, String name, String type, String goal, Instant now) {
        this.user = user;
        this.name = name;
        this.type = type;
        this.goal = goal;
        this.createdAt = now;
        this.lastActivityAt = now;
    }

    public void recordCheckpoint(Instant at) {
        this.lastCheckpointAt = at;
        this.lastActivityAt = at;
    }

    public void changeLatestContext(String progress, String nextAction) {
        this.lastProgress = progress;
        this.nextAction = nextAction;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public String getGoal() {
        return goal;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getLastCheckpointAt() {
        return lastCheckpointAt;
    }

    public String getLastProgress() {
        return lastProgress;
    }

    public String getNextAction() {
        return nextAction;
    }
}
