package com.example.ap.projects.civic_watch.repository;

import com.example.ap.projects.civic_watch.entity.ComplaintUpvote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ComplaintUpvoteRepository extends JpaRepository<ComplaintUpvote, Integer> {
    
    /**
     * Check if a user has already upvoted a complaint
     */
    Optional<ComplaintUpvote> findByComplaintComplaintIdAndUserUserId(int complaintId, int userId);
    
    /**
     * Count total upvotes for a complaint
     */
    @Query("SELECT COUNT(u) FROM ComplaintUpvote u WHERE u.complaint.complaintId = :complaintId")
    long countByComplaintId(@Param("complaintId") int complaintId);
    
    /**
     * Delete upvote by complaint and user (for un-upvoting if needed)
     */
    void deleteByComplaintComplaintIdAndUserUserId(int complaintId, int userId);
}

