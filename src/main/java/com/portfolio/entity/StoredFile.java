package com.portfolio.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="files",uniqueConstraints=@UniqueConstraint(name="uk_files_storage_key",columnNames="storage_key"))
public class StoredFile {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="owner_user_id",nullable=false)
    private User owner;
    @Column(name="storage_key",nullable=false,length=80) private String storageKey;
    @Column(name="original_name",nullable=false,length=180) private String originalName;
    @Column(name="mime_type",nullable=false,length=120) private String mimeType;
    @Column(name="size_bytes",nullable=false) private long sizeBytes;
    @Column(name="visibility",nullable=false,length=20) private String visibility="PRIVATE";
    @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
    protected StoredFile() { }
    public StoredFile(User owner,String storageKey,String originalName,String mimeType,long sizeBytes){this.owner=owner;this.storageKey=storageKey;this.originalName=originalName;this.mimeType=mimeType;this.sizeBytes=sizeBytes;}
    @PrePersist void onCreate(){createdAt=LocalDateTime.now();}
    public Long getId(){return id;}
    public String getStorageKey(){return storageKey;}
    public String getOriginalName(){return originalName;}
    public String getMimeType(){return mimeType;}
    public long getSizeBytes(){return sizeBytes;}
}
