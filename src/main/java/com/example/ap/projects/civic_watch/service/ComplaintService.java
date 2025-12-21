package com.example.ap.projects.civic_watch.service;

import com.example.ap.projects.civic_watch.dto.ComplaintDTO;
import com.example.ap.projects.civic_watch.dto.ComplaintFilterDTO;
import com.example.ap.projects.civic_watch.utils.ComplaintStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ComplaintService {
    ComplaintDTO createComplaint(ComplaintDTO complaintDTO, List<MultipartFile> photos);
    List<ComplaintDTO> getComplaintsByUserId(int userId);
    List<ComplaintDTO> getAllComplaints();
    ComplaintDTO getComplaintById(int complaintId);
    ComplaintDTO updateComplaintStatus(int complaintId, ComplaintStatus status);
    
    // New methods for filtering and pagination
    Page<ComplaintDTO> getComplaintsWithFilters(ComplaintFilterDTO filter, Pageable pageable, Integer userId);
}

