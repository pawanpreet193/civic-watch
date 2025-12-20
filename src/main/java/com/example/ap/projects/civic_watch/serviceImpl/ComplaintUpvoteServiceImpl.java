package com.example.ap.projects.civic_watch.serviceImpl;

import com.example.ap.projects.civic_watch.entity.Complaint;
import com.example.ap.projects.civic_watch.entity.ComplaintUpvote;
import com.example.ap.projects.civic_watch.entity.User;
import com.example.ap.projects.civic_watch.repository.ComplaintRepository;
import com.example.ap.projects.civic_watch.repository.ComplaintUpvoteRepository;
import com.example.ap.projects.civic_watch.repository.UserRepository;
import com.example.ap.projects.civic_watch.service.ComplaintUpvoteService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintUpvoteServiceImpl implements ComplaintUpvoteService {

    private final ComplaintUpvoteRepository complaintUpvoteRepository;
    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;

    @Transactional
    @Override
    public boolean toggleUpvote(int complaintId, int userId) {
        log.info("Toggling upvote for complaint {} by user {}", complaintId, userId);
        
        // Find complaint
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new RuntimeException("Complaint not found with ID: " + complaintId));
        
        // Find user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        
        // Check if upvote already exists
        Optional<ComplaintUpvote> existingUpvote = complaintUpvoteRepository.findByComplaintComplaintIdAndUserUserId(complaintId, userId);
        
        if (existingUpvote.isPresent()) {
            // Remove upvote (un-upvote)
            complaintUpvoteRepository.delete(existingUpvote.get());
            log.info("Upvote removed for complaint {} by user {}", complaintId, userId);
            return false;
        } else {
            // Add upvote
            ComplaintUpvote upvote = new ComplaintUpvote();
            upvote.setComplaint(complaint);
            upvote.setUser(user);
            complaintUpvoteRepository.save(upvote);
            log.info("Upvote added for complaint {} by user {}", complaintId, userId);
            return true;
        }
    }

    @Override
    public long getUpvoteCount(int complaintId) {
        return complaintUpvoteRepository.countByComplaintId(complaintId);
    }

    @Override
    public boolean hasUserUpvoted(int complaintId, int userId) {
        return complaintUpvoteRepository.findByComplaintComplaintIdAndUserUserId(complaintId, userId).isPresent();
    }
}

