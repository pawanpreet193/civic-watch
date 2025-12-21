package com.example.ap.projects.civic_watch.dto;

import com.example.ap.projects.civic_watch.utils.ComplaintStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsStatusDTO {
    private ComplaintStatus status;
    private Long count;
}

