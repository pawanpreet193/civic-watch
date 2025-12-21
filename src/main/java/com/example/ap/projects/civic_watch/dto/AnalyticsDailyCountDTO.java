package com.example.ap.projects.civic_watch.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsDailyCountDTO {
    private LocalDate date;
    private Long count;
}

