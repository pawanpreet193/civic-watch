package com.example.ap.projects.civic_watch.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsResolutionDTO {
    /**
     * Average resolution time in hours (may be fractional).
     */
    private Double averageHours;
}

