package com.stilog.be.checkpoint;

import com.stilog.be.work.Work;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

/** 비워 둔 항목은 null로 저장한다. */
@Entity
@Table(name = "checkpoints", uniqueConstraints = @UniqueConstraint(columnNames = {"work_id", "request_key"}))
public class Checkpoint {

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
    @JoinColumn(name = "work_id", nullable = false)
    private Work work;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CheckpointKind kind;

    @Column(length = 2000)
    private String progress;

    @Column(length = 2000)
    private String thought;

    @Column(length = 2000)
    private String decision;

    @Column(length = 2000)
    private String nextAction;

    @Column(length = 2000)
    private String memo;

    @Column(nullable = false)
    private Instant createdAt;

    protected Checkpoint() {
    }

    public Checkpoint(Work work, CheckpointKind kind, String progress, String thought, String decision,
                      String nextAction, String memo, Instant createdAt) {
        this.work = work;
        this.kind = kind;
        this.progress = progress;
        this.thought = thought;
        this.decision = decision;
        this.nextAction = nextAction;
        this.memo = memo;
        this.createdAt = createdAt;
    }

    /** null인 항목은 바꾸지 않는다. */
    public void fill(String progress, String thought, String decision, String nextAction, String memo) {
        this.progress = progress != null ? progress : this.progress;
        this.thought = thought != null ? thought : this.thought;
        this.decision = decision != null ? decision : this.decision;
        this.nextAction = nextAction != null ? nextAction : this.nextAction;
        this.memo = memo != null ? memo : this.memo;
    }

    public Long getId() {
        return id;
    }

    public Work getWork() {
        return work;
    }

    public CheckpointKind getKind() {
        return kind;
    }

    public String getProgress() {
        return progress;
    }

    public String getThought() {
        return thought;
    }

    public String getDecision() {
        return decision;
    }

    public String getNextAction() {
        return nextAction;
    }

    public String getMemo() {
        return memo;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
