package com.example.ap.projects.civic_watch.controller;

import com.example.ap.projects.civic_watch.dto.ComplaintDTO;
import com.example.ap.projects.civic_watch.dto.ComplaintMapDTO;
import com.example.ap.projects.civic_watch.dto.UserDTO;
import com.example.ap.projects.civic_watch.entity.User;
import com.example.ap.projects.civic_watch.repository.UserRepository;
import com.example.ap.projects.civic_watch.service.ComplaintService;
import com.example.ap.projects.civic_watch.service.ComplaintUpvoteService;
import com.example.ap.projects.civic_watch.service.UserService;
import com.example.ap.projects.civic_watch.utils.ComplaintCategory;
import com.example.ap.projects.civic_watch.utils.ComplaintStatus;
import com.example.ap.projects.civic_watch.utils.Userrole;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class ViewController {

    private final UserService userService;
    private final ComplaintService complaintService;
    private final ComplaintUpvoteService complaintUpvoteService;
    private final UserRepository userRepository;

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("userDTO", new UserDTO());
        model.addAttribute("roles", Userrole.values());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("userDTO") UserDTO userDTO,
                               BindingResult bindingResult,
                               @RequestParam("password") String password,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", Userrole.values());
            return "register";
        }

        try {
            // Map password from form to passwordHash in DTO
            userDTO.setPasswordHash(password);
            
            // Set default role if not provided
            if (userDTO.getUserrole() == null) {
                userDTO.setUserrole(Userrole.LOCAL_USER);
            }

            // Register the user
            userService.registerUser(userDTO);
            
            redirectAttributes.addFlashAttribute("success", 
                "Registration successful! Please login with your credentials.");
            return "redirect:/login";
            
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("roles", Userrole.values());
            
            // Set specific field errors if available
            String errorMessage = e.getMessage().toLowerCase();
            if (errorMessage.contains("email")) {
                model.addAttribute("emailError", e.getMessage());
            } else if (errorMessage.contains("username")) {
                model.addAttribute("usernameError", e.getMessage());
            } else if (errorMessage.contains("contact number")) {
                model.addAttribute("contactNumberError", e.getMessage());
            }
            
            return "register";
        }
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @GetMapping("/")
    public String showHomePage() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String showDashboard(@RequestParam(value = "sort", defaultValue = "newest") String sort,
                               Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findUserByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isOfficial = hasRole(authentication, "ROLE_OFFICIAL");
        boolean isLocalUser = hasRole(authentication, "ROLE_LOCAL_USER");
        
        List<ComplaintDTO> complaints;
        
        if (isOfficial) {
            // Official can see all complaints
            complaints = complaintService.getAllComplaints();
        } else {
            // Local user can only see their own complaints
            complaints = complaintService.getComplaintsByUserId(user.getUserId());
        }
        
        // Populate hasUpvoted for each complaint
        for (ComplaintDTO complaint : complaints) {
            complaint.setHasUpvoted(complaintUpvoteService.hasUserUpvoted(
                complaint.getComplaintId(), 
                user.getUserId()
            ));
        }
        
        // Sort complaints based on sort parameter
        switch (sort) {
            case "oldest":
                complaints.sort((a, b) -> {
                    if (a.getCreatedAt() == null && b.getCreatedAt() == null) return 0;
                    if (a.getCreatedAt() == null) return -1;
                    if (b.getCreatedAt() == null) return 1;
                    return a.getCreatedAt().compareTo(b.getCreatedAt());
                });
                break;
            case "mostUpvoted":
                complaints.sort((a, b) -> {
                    long aCount = a.getUpvoteCount() != null ? a.getUpvoteCount() : 0L;
                    long bCount = b.getUpvoteCount() != null ? b.getUpvoteCount() : 0L;
                    return Long.compare(bCount, aCount); // Descending order
                });
                break;
            case "newest":
            default:
                complaints.sort((a, b) -> {
                    if (a.getCreatedAt() == null && b.getCreatedAt() == null) return 0;
                    if (a.getCreatedAt() == null) return 1;
                    if (b.getCreatedAt() == null) return -1;
                    return b.getCreatedAt().compareTo(a.getCreatedAt());
                });
                break;
        }

        model.addAttribute("user", user);
        model.addAttribute("complaints", complaints);
        model.addAttribute("complaintCount", complaints.size());
        model.addAttribute("isLocalUser", isLocalUser);
        model.addAttribute("isOfficial", isOfficial);
        model.addAttribute("statuses", ComplaintStatus.values());
        model.addAttribute("currentSort", sort);
        
        return "dashboard";
    }

    @GetMapping("/complaint")
    public String showComplaintForm(Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        // Check if user has LOCAL_USER role
        if (!hasRole(authentication, "ROLE_LOCAL_USER")) {
            throw new AccessDeniedException("Only LOCAL_USER role can create complaints");
        }

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findUserByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        ComplaintDTO complaintDTO = new ComplaintDTO();
        complaintDTO.setUserId(user.getUserId());

        model.addAttribute("complaintDTO", complaintDTO);
        model.addAttribute("categories", ComplaintCategory.values());
        return "complaint";
    }

    @PostMapping("/complaint")
    public String submitComplaint(@Valid @ModelAttribute("complaintDTO") ComplaintDTO complaintDTO,
                                  BindingResult bindingResult,
                                  @RequestParam(value = "photoFiles", required = false) List<MultipartFile> photos,
                                  Authentication authentication,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        // Check if user has LOCAL_USER role
        if (!hasRole(authentication, "ROLE_LOCAL_USER")) {
            throw new AccessDeniedException("Only LOCAL_USER role can create complaints");
        }

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findUserByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Security: Ensure user can only create complaints for themselves
        if (!complaintDTO.getUserId().equals(user.getUserId())) {
            model.addAttribute("error", "You can only create complaints for your own account");
            model.addAttribute("categories", ComplaintCategory.values());
            return "complaint";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", ComplaintCategory.values());
            return "complaint";
        }

        try {
            ComplaintDTO savedComplaint = complaintService.createComplaint(complaintDTO, photos);
            redirectAttributes.addFlashAttribute("success", 
                "Complaint submitted successfully! Your complaint ID is: " + savedComplaint.getComplaintId());
            return "redirect:/dashboard";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("categories", ComplaintCategory.values());
            return "complaint";
        }
    }

    @PostMapping("/complaint/{complaintId}/status")
    public String updateComplaintStatus(@PathVariable("complaintId") int complaintId,
                                       @RequestParam("status") ComplaintStatus status,
                                       Authentication authentication,
                                       RedirectAttributes redirectAttributes) {
        
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        // Only OFFICIAL can update complaint status
        if (!hasRole(authentication, "ROLE_OFFICIAL")) {
            throw new AccessDeniedException("Only OFFICIAL role can update complaint status");
        }

        try {
            complaintService.updateComplaintStatus(complaintId, status);
            redirectAttributes.addFlashAttribute("success", 
                "Complaint status updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Failed to update status: " + e.getMessage());
        }
        
        return "redirect:/dashboard";
    }

    @PostMapping("/complaint/{complaintId}/upvote")
    public String upvoteComplaint(@PathVariable("complaintId") int complaintId,
                                  Authentication authentication,
                                  RedirectAttributes redirectAttributes) {
        
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        try {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            User user = userRepository.findUserByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            boolean upvoted = complaintUpvoteService.toggleUpvote(complaintId, user.getUserId());
            String message = upvoted ? "Complaint upvoted successfully!" : "Upvote removed successfully!";
            redirectAttributes.addFlashAttribute("success", message);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Failed to upvote complaint: " + e.getMessage());
        }
        
        return "redirect:/dashboard";
    }

    @GetMapping("/complaints/map")
    @ResponseBody
    public List<ComplaintMapDTO> getComplaintsForMap(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }

        // Only officials can view the map with all complaints
        if (!hasRole(authentication, "ROLE_OFFICIAL")) {
            throw new AccessDeniedException("Only OFFICIAL role can view the map");
        }

        List<ComplaintDTO> complaints = complaintService.getAllComplaints();
        
        // Convert to map DTOs, filtering out complaints without location
        return complaints.stream()
                .filter(c -> c.getLatitude() != null && c.getLongitude() != null)
                .map(c -> {
                    ComplaintMapDTO mapDTO = new ComplaintMapDTO();
                    mapDTO.setComplaintId(c.getComplaintId());
                    mapDTO.setLatitude(c.getLatitude());
                    mapDTO.setLongitude(c.getLongitude());
                    mapDTO.setCategory(c.getCategory() != null ? c.getCategory().name() : null);
                    mapDTO.setDescription(c.getDescription());
                    mapDTO.setStatus(c.getStatus() != null ? c.getStatus().name() : null);
                    mapDTO.setUpvoteCount(c.getUpvoteCount() != null ? c.getUpvoteCount().intValue() : 0);
                    return mapDTO;
                })
                .collect(Collectors.toList());
    }

    /**
     * Helper method to check if user has a specific role
     */
    private boolean hasRole(Authentication authentication, String role) {
        if (authentication == null || authentication.getAuthorities() == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.equals(role));
    }
}

