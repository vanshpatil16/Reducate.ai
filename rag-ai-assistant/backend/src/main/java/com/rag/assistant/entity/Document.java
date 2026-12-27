package com.rag.assistant.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="documents")
public class Document {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @Column(nullable=false) private String filename;
    @Column(name="file_path", nullable=false) private String filePath;
    @Column(name="total_pages") private Integer totalPages;
    @Column(name="file_size") private long fileSize;
    @Enumerated(EnumType.STRING) @Column(name="ingestion_status", nullable=false)
    private IngestionStatus ingestionStatus = IngestionStatus.UPLOADED;
    @Column(name="uploaded_at", nullable=false) private Instant uploadedAt = Instant.now();
    @Column(name="progress") private int progress;
    @Column(name="error_message", columnDefinition="text") private String errorMessage;

    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public String getFilename(){return filename;} public void setFilename(String filename){this.filename=filename;}
    public String getFilePath(){return filePath;} public void setFilePath(String filePath){this.filePath=filePath;}
    public Integer getTotalPages(){return totalPages;} public void setTotalPages(Integer totalPages){this.totalPages=totalPages;}
    public long getFileSize(){return fileSize;} public void setFileSize(long fileSize){this.fileSize=fileSize;}
    public IngestionStatus getIngestionStatus(){return ingestionStatus;} public void setIngestionStatus(IngestionStatus ingestionStatus){this.ingestionStatus=ingestionStatus;}
    public Instant getUploadedAt(){return uploadedAt;} public void setUploadedAt(Instant uploadedAt){this.uploadedAt=uploadedAt;}
    public int getProgress(){return progress;} public void setProgress(int progress){this.progress=progress;}
    public String getErrorMessage(){return errorMessage;} public void setErrorMessage(String errorMessage){this.errorMessage=errorMessage;}
}
