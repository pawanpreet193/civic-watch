package com.example.ap.projects.civic_watch.serviceImpl;

import com.example.ap.projects.civic_watch.dto.ComplaintDTO;
import com.example.ap.projects.civic_watch.entity.Complaint;
import com.example.ap.projects.civic_watch.entity.User;
import com.example.ap.projects.civic_watch.repository.ComplaintRepository;
import com.example.ap.projects.civic_watch.repository.UserRepository;
import com.example.ap.projects.civic_watch.service.ComplaintService;
import com.example.ap.projects.civic_watch.service.S3Service;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final S3Service s3Service;
    private final ModelMapper modelMapper;

    @Transactional
    @Override
    public ComplaintDTO createComplaint(ComplaintDTO complaintDTO, List<MultipartFile> photos) {
        // Find user
        User user = userRepository.findById(complaintDTO.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + complaintDTO.getUserId()));

        // Upload photos to S3 and get S3 keys
        List<String> s3Keys = new java.util.ArrayList<>();
        if (photos != null && !photos.isEmpty()) {
            // Filter out empty files
            List<MultipartFile> validPhotos = photos.stream()
                    .filter(file -> file != null && !file.isEmpty())
                    .collect(Collectors.toList());
            if (!validPhotos.isEmpty()) {
                s3Keys = s3Service.uploadFiles(validPhotos, "complaints");
            }
        }

        // Create complaint entity
        Complaint complaint = new Complaint();
        complaint.setUser(user);
        complaint.setCategory(complaintDTO.getCategory());
        complaint.setPhotos(s3Keys);

        // Save complaint
        Complaint savedComplaint = complaintRepository.save(complaint);

        // Convert to DTO and return
        ComplaintDTO result = modelMapper.map(savedComplaint, ComplaintDTO.class);
        result.setUserId(savedComplaint.getUser().getUserId());
        return result;
    }

    @Override
    public List<ComplaintDTO> getComplaintsByUserId(int userId) {
        List<Complaint> complaints = complaintRepository.findByUserUserId(userId);
        return complaints.stream()
                .map(complaint -> {
                    ComplaintDTO dto = modelMapper.map(complaint, ComplaintDTO.class);
                    dto.setUserId(complaint.getUser().getUserId());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public ComplaintDTO getComplaintById(int complaintId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new RuntimeException("Complaint not found with ID: " + complaintId));
        ComplaintDTO dto = modelMapper.map(complaint, ComplaintDTO.class);
        dto.setUserId(complaint.getUser().getUserId());
        return dto;
    }
}

