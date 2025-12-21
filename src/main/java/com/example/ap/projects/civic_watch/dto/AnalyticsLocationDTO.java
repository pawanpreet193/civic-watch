package com.example.ap.projects.civic_watch.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsLocationDTO {
    private Double latitude;
    private Double longitude;
    private Long count;
}

