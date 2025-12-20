package com.example.ap.projects.civic_watch.service;

public interface ComplaintUpvoteService {
    /**
     * Toggle upvote for a complaint by a user
     * If already upvoted, removes the upvote; otherwise, adds an upvote
     * @param complaintId The ID of the complaint
     * @param userId The ID of the user
     * @return true if upvote was added, false if upvote was removed
     */
    boolean toggleUpvote(int complaintId, int userId);
    
    /**
     * Get the upvote count for a complaint
     * @param complaintId The ID of the complaint
     * @return The number of upvotes
     */
    long getUpvoteCount(int complaintId);
    
    /**
     * Check if a user has upvoted a complaint
     * @param complaintId The ID of the complaint
     * @param userId The ID of the user
     * @return true if the user has upvoted, false otherwise
     */
    boolean hasUserUpvoted(int complaintId, int userId);
}

