package com.unibutler.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document
public class Schedule {
    @Id
    private String id;

    private String userId;
    private String fileName;
    private String originalFileName;
    private String fileType;
    private long fileSize;
    private String filePath;
    private String description;

    private LocalDateTime uploadedAt;
    private LocalDateTime updatedAt;

    private boolean isActive;
}
