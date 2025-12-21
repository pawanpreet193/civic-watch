package com.example.ap.projects.civic_watch.serviceImpl;

import com.example.ap.projects.civic_watch.dto.AnalyticsCategoryDTO;
import com.example.ap.projects.civic_watch.dto.AnalyticsDailyCountDTO;
import com.example.ap.projects.civic_watch.dto.AnalyticsLocationDTO;
import com.example.ap.projects.civic_watch.dto.AnalyticsResolutionDTO;
import com.example.ap.projects.civic_watch.dto.AnalyticsStatusDTO;
import com.example.ap.projects.civic_watch.repository.ComplaintRepository;
import com.example.ap.projects.civic_watch.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final ComplaintRepository complaintRepository;

    @Override
    public List<AnalyticsCategoryDTO> getCategoryDistribution() {
        return complaintRepository.countByCategory();
    }

    @Override
    public List<AnalyticsStatusDTO> getStatusDistribution() {
        return complaintRepository.countByStatus();
    }

    @Override
    public List<AnalyticsDailyCountDTO> getDailyComplaintTrend() {
        return complaintRepository.countByDate()
                .stream()
                .map(this::mapDailyRow)
                .collect(Collectors.toList());
    }

    @Override
    public AnalyticsResolutionDTO getAverageResolutionTime() {
        Double avgHours = complaintRepository.findAverageResolutionHours();
        if (avgHours == null) {
            return new AnalyticsResolutionDTO(0.0);
        }
        return new AnalyticsResolutionDTO(avgHours);
    }

    @Override
    public List<AnalyticsLocationDTO> getTopLocations() {
        return complaintRepository.findTopLocations()
                .stream()
                .map(this::mapLocationRow)
                .collect(Collectors.toList());
    }

    private AnalyticsDailyCountDTO mapDailyRow(Object[] row) {
        // row[0] -> LocalDate (from CAST), row[1] -> count
        LocalDate date = row[0] instanceof java.sql.Date
                ? ((java.sql.Date) row[0]).toLocalDate()
                : (LocalDate) row[0];
        Long count = convertNumber(row[1]);
        return new AnalyticsDailyCountDTO(date, count);
    }

    private AnalyticsLocationDTO mapLocationRow(Object[] row) {
        Double lat = convertDecimal(row[0]);
        Double lon = convertDecimal(row[1]);
        Long count = convertNumber(row[2]);
        return new AnalyticsLocationDTO(lat, lon, count);
    }

    private Long convertNumber(Object value) {
        if (value == null) return 0L;
        if (value instanceof Long l) return l;
        if (value instanceof Integer i) return i.longValue();
        if (value instanceof BigInteger bi) return bi.longValue();
        if (value instanceof BigDecimal bd) return bd.longValue();
        return Long.parseLong(value.toString());
    }

    private Double convertDecimal(Object value) {
        if (value == null) return null;
        if (value instanceof Double d) return d;
        if (value instanceof BigDecimal bd) return bd.doubleValue();
        if (value instanceof Float f) return f.doubleValue();
        return Double.parseDouble(value.toString());
    }
}

