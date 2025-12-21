package com.example.ap.projects.civic_watch.service;

import com.example.ap.projects.civic_watch.dto.AnalyticsCategoryDTO;
import com.example.ap.projects.civic_watch.dto.AnalyticsDailyCountDTO;
import com.example.ap.projects.civic_watch.dto.AnalyticsLocationDTO;
import com.example.ap.projects.civic_watch.dto.AnalyticsResolutionDTO;
import com.example.ap.projects.civic_watch.dto.AnalyticsStatusDTO;

import java.util.List;

public interface AnalyticsService {
    List<AnalyticsCategoryDTO> getCategoryDistribution();
    List<AnalyticsStatusDTO> getStatusDistribution();
    List<AnalyticsDailyCountDTO> getDailyComplaintTrend();
    AnalyticsResolutionDTO getAverageResolutionTime();
    List<AnalyticsLocationDTO> getTopLocations();
}

