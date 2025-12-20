package com.example.ap.projects.civic_watch.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintMapDTO {
    private Integer complaintId;
    private Double latitude;
    private Double longitude;
    private String category;
    private String description;
    private String status;
    private Integer upvoteCount;
}

