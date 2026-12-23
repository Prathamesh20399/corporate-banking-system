package com.ltm.cbcms.corporateonboardingservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "document_metadata")
@Getter @Setter @NoArgsConstructor
public class DocumentMetadata {
    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "application_id", nullable = false, length = 36)
    private String applicationId;

    @Column(name = "document_type", nullable = false, length = 50)
    private String documentType;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "private_storage_key", nullable = false, length = 255)
    private String privateStorageKey;

    @Column(length = 128)
    private String checksum;

    @Column(name = "uploaded_by", nullable = false, length = 36)
    private String uploadedBy;

    @Column(name = "uploaded_at", nullable = false, updatable = false)
    private Instant uploadedAt;

    @Column(name = "scan_status", nullable = false, length = 20)
    private String scanStatus;

    @PrePersist
    void onCreate() {
        if (id == null) id = UUID.randomUUID().toString();
        uploadedAt = Instant.now();
    }
}