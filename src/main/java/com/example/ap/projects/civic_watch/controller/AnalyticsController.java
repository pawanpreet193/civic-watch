package com.example.ap.projects.civic_watch.controller;

import com.example.ap.projects.civic_watch.dto.AnalyticsCategoryDTO;
import com.example.ap.projects.civic_watch.dto.AnalyticsDailyCountDTO;
import com.example.ap.projects.civic_watch.dto.AnalyticsLocationDTO;
import com.example.ap.projects.civic_watch.dto.AnalyticsResolutionDTO;
import com.example.ap.projects.civic_watch.dto.AnalyticsStatusDTO;
import com.example.ap.projects.civic_watch.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping
    public String showAnalytics(Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }
        if (!hasRole(authentication, "ROLE_OFFICIAL")) {
            throw new AccessDeniedException("Only OFFICIAL role can view analytics");
        }

        List<AnalyticsCategoryDTO> categories = analyticsService.getCategoryDistribution();
        List<AnalyticsStatusDTO> statuses = analyticsService.getStatusDistribution();
        List<AnalyticsDailyCountDTO> dailyTrend = analyticsService.getDailyComplaintTrend();
        AnalyticsResolutionDTO avgResolution = analyticsService.getAverageResolutionTime();
        List<AnalyticsLocationDTO> topLocations = analyticsService.getTopLocations();

        model.addAttribute("categoryDistribution", categories);
        model.addAttribute("statusDistribution", statuses);
        model.addAttribute("dailyTrend", dailyTrend);
        model.addAttribute("avgResolution", avgResolution);
        model.addAttribute("topLocations", topLocations);

        return "analytics";
    }

    private boolean hasRole(Authentication authentication, String role) {
        if (authentication == null || authentication.getAuthorities() == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.equals(role));
    }
}

