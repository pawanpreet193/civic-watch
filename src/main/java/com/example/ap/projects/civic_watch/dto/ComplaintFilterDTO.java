package com.example.ap.projects.civic_watch.dto;

import com.example.ap.projects.civic_watch.utils.ComplaintCategory;
import com.example.ap.projects.civic_watch.utils.ComplaintStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintFilterDTO {
    private ComplaintCategory category;
    private ComplaintStatus status;
    private LocalDate startDate;
    private LocalDate endDate;

    private String keyword; // Search in description
    private Integer page = 0;
    private Integer size = 10;
    private String sortBy = "newest"; // newest, oldest, mostUpvoted
}

