package com.example.ap.projects.civic_watch.repository;

import com.example.ap.projects.civic_watch.dto.AnalyticsCategoryDTO;
import com.example.ap.projects.civic_watch.dto.AnalyticsStatusDTO;
import com.example.ap.projects.civic_watch.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Integer>, JpaSpecificationExecutor<Complaint> {
    List<Complaint> findByUserUserId(int userId);

    @Query("SELECT new com.example.ap.projects.civic_watch.dto.AnalyticsCategoryDTO(c.category, COUNT(c)) " +
            "FROM Complaint c GROUP BY c.category")
    List<AnalyticsCategoryDTO> countByCategory();

    @Query("SELECT new com.example.ap.projects.civic_watch.dto.AnalyticsStatusDTO(c.status, COUNT(c)) " +
            "FROM Complaint c GROUP BY c.status")
    List<AnalyticsStatusDTO> countByStatus();

    @Query(value = """
            SELECT CAST(c.created_at AS date) AS date, COUNT(*) AS count
            FROM complaints c
            GROUP BY CAST(c.created_at AS date)
            ORDER BY date
            """, nativeQuery = true)
    List<Object[]> countByDate();

    @Query(value = """
            SELECT AVG(EXTRACT(EPOCH FROM (c.updated_at - c.created_at))/3600)
            FROM complaints c
            WHERE c.status = 'RESOLVED'
            """, nativeQuery = true)
    Double findAverageResolutionHours();

    @Query(value = """
            SELECT ROUND(c.latitude::numeric, 3) AS lat,
                   ROUND(c.longitude::numeric, 3) AS lon,
                   COUNT(*) AS count
            FROM complaints c
            WHERE c.latitude IS NOT NULL AND c.longitude IS NOT NULL
            GROUP BY lat, lon
            ORDER BY count DESC
            LIMIT 10
            """, nativeQuery = true)
    List<Object[]> findTopLocations();
}

