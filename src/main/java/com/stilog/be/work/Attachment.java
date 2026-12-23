package com.stilog.be.work;

import jakarta.persistence.*;

@Entity
@Table(name = "work_files")
class Attachment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    Work work;
    String filename;
    String mediaType;
    int byteCount;

    @Lob @Column(length = 5242880, nullable = false)
    byte[] data;

    protected Attachment() {}

    Attachment(Work work, String filename, String mediaType, byte[] data) {
        this.work = work;
        this.filename = filename;
        this.mediaType = mediaType;
        this.data = data;
        this.byteCount = data.length;
    }
}
