package com.example.ap.projects.civic_watch.dto;

import com.example.ap.projects.civic_watch.utils.ComplaintCategory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsCategoryDTO {
    private ComplaintCategory category;
    private Long count;
}

