package com.example.ap.projects.civic_watch.service;

import com.example.ap.projects.civic_watch.dto.ComplaintDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ComplaintService {
    ComplaintDTO createComplaint(ComplaintDTO complaintDTO, List<MultipartFile> photos);
    List<ComplaintDTO> getComplaintsByUserId(int userId);
    ComplaintDTO getComplaintById(int complaintId);
}

