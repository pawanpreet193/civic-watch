package com.example.ap.projects.civic_watch.dto;

import com.example.ap.projects.civic_watch.utils.ComplaintCategory;
import com.example.ap.projects.civic_watch.utils.ComplaintStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintDTO {
    
    private Integer complaintId;
    
    @NotNull(message = "User ID is required")
    private Integer userId;
    
    @NotNull(message = "Category is required")
    private ComplaintCategory category;

    private String description;

    private ComplaintStatus status;
    
    private List<String> photos = new ArrayList<>(); // S3 keys
    
    private List<String> photoUrls = new ArrayList<>(); // Presigned URLs for viewing
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // Additional fields for official view
    private String complainerUsername;
    private String complainerEmail;
    private String complainerContactNumber;
    
    // Upvote fields
    private Long upvoteCount = 0L;
    private Boolean hasUpvoted = false;
    
    // Location fields
    private Double latitude;
    private Double longitude;
}

