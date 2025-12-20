package com.example.ap.projects.civic_watch.serviceImpl;

import com.example.ap.projects.civic_watch.dto.ComplaintDTO;
import com.example.ap.projects.civic_watch.entity.Complaint;
import com.example.ap.projects.civic_watch.entity.User;
import com.example.ap.projects.civic_watch.repository.ComplaintRepository;
import com.example.ap.projects.civic_watch.repository.UserRepository;
import com.example.ap.projects.civic_watch.service.ComplaintService;
import com.example.ap.projects.civic_watch.service.ComplaintUpvoteService;
import com.example.ap.projects.civic_watch.service.S3Service;
import com.example.ap.projects.civic_watch.utils.ComplaintStatus;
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
    private final ComplaintUpvoteService complaintUpvoteService;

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
        complaint.setDescription((complaintDTO.getDescription()));
        complaint.setStatus(ComplaintStatus.PENDING); // Default status
        complaint.setPhotos(s3Keys);
        // Set location if provided
        complaint.setLatitude(complaintDTO.getLatitude());
        complaint.setLongitude(complaintDTO.getLongitude());

        // Save complaint
        Complaint savedComplaint = complaintRepository.save(complaint);

        // Convert to DTO and return
        ComplaintDTO result = modelMapper.map(savedComplaint, ComplaintDTO.class);
        result.setUserId(savedComplaint.getUser().getUserId());
        result.setStatus(savedComplaint.getStatus());
        // Add upvote count (will be 0 for new complaint)
        result.setUpvoteCount(0L);
        // Add location data
        result.setLatitude(savedComplaint.getLatitude());
        result.setLongitude(savedComplaint.getLongitude());
        return result;
    }

    @Override
    public List<ComplaintDTO> getComplaintsByUserId(int userId) {
        List<Complaint> complaints = complaintRepository.findByUserUserId(userId);
        return complaints.stream()
                .map(complaint -> {
                    ComplaintDTO dto = modelMapper.map(complaint, ComplaintDTO.class);
                    dto.setUserId(complaint.getUser().getUserId());
                    dto.setStatus(complaint.getStatus());
                    // Add upvote count
                    dto.setUpvoteCount(complaintUpvoteService.getUpvoteCount(complaint.getComplaintId()));
                    // Add location data
                    dto.setLatitude(complaint.getLatitude());
                    dto.setLongitude(complaint.getLongitude());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<ComplaintDTO> getAllComplaints() {
        List<Complaint> complaints = complaintRepository.findAll();
        return complaints.stream()
                .map(complaint -> {
                    ComplaintDTO dto = modelMapper.map(complaint, ComplaintDTO.class);
                    dto.setUserId(complaint.getUser().getUserId());
                    dto.setStatus(complaint.getStatus());
                    dto.setDescription(complaint.getDescription());
                    // Add complainer details for official view
                    User user = complaint.getUser();
                    dto.setComplainerUsername(user.getUsername());
                    dto.setComplainerEmail(user.getEmail());
                    dto.setComplainerContactNumber(user.getContactNumber());
                    // Generate presigned URLs for photos
                    if (complaint.getPhotos() != null && !complaint.getPhotos().isEmpty()) {
                        dto.setPhotoUrls(s3Service.generatePresignedUrls(complaint.getPhotos()));
                    }
                    // Add upvote count
                    dto.setUpvoteCount(complaintUpvoteService.getUpvoteCount(complaint.getComplaintId()));
                    // Add location data
                    dto.setLatitude(complaint.getLatitude());
                    dto.setLongitude(complaint.getLongitude());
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
        dto.setStatus(complaint.getStatus());
        // Add upvote count
        dto.setUpvoteCount(complaintUpvoteService.getUpvoteCount(complaint.getComplaintId()));
        // Add location data
        dto.setLatitude(complaint.getLatitude());
        dto.setLongitude(complaint.getLongitude());
        return dto;
    }

    @Transactional
    @Override
    public ComplaintDTO updateComplaintStatus(int complaintId, ComplaintStatus status) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new RuntimeException("Complaint not found with ID: " + complaintId));
        complaint.setStatus(status);
        Complaint updatedComplaint = complaintRepository.save(complaint);
        
        ComplaintDTO dto = modelMapper.map(updatedComplaint, ComplaintDTO.class);
        dto.setUserId(updatedComplaint.getUser().getUserId());
        dto.setStatus(updatedComplaint.getStatus());
        // Add upvote count
        dto.setUpvoteCount(complaintUpvoteService.getUpvoteCount(updatedComplaint.getComplaintId()));
        return dto;
    }
}

