package com.example.ap.projects.civic_watch.dto;

import com.example.ap.projects.civic_watch.utils.ComplaintCategory;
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
    
    private List<String> photos = new ArrayList<>();
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}

