package com.example.ap.projects.civic_watch.controller;

import com.example.ap.projects.civic_watch.dto.ComplaintDTO;
import com.example.ap.projects.civic_watch.dto.UserDTO;
import com.example.ap.projects.civic_watch.entity.User;
import com.example.ap.projects.civic_watch.repository.UserRepository;
import com.example.ap.projects.civic_watch.service.ComplaintService;
import com.example.ap.projects.civic_watch.service.UserService;
import com.example.ap.projects.civic_watch.utils.ComplaintCategory;
import com.example.ap.projects.civic_watch.utils.Userrole;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ViewController {

    private final UserService userService;
    private final ComplaintService complaintService;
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
        return "index";
    }

    @GetMapping("/complaint")
    public String showComplaintForm(Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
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
                                  @RequestParam(value = "photos", required = false) List<MultipartFile> photos,
                                  Authentication authentication,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {

        System.out.println("ComplaintDTO: " + complaintDTO);
        System.out.println("Binding Result : " + bindingResult);
        System.out.println("Authentication: " + authentication);
        System.out.println("Redirect Attributes: " + redirectAttributes);

        
        if (authentication == null || !authentication.isAuthenticated()) {
            System.out.println("User is not authenticated. Redirecting to login.");
            return "redirect:/login";
        }

        if (bindingResult.hasErrors()) {
            System.out.println("Validation errors found: " + bindingResult.getAllErrors());
            model.addAttribute("categories", ComplaintCategory.values());
            return "complaint";
        }

        try {
            System.out.println("Submitting complaint for user ID: " + complaintDTO.getUserId());
            ComplaintDTO savedComplaint = complaintService.createComplaint(complaintDTO, photos);
            redirectAttributes.addFlashAttribute("success", 
                "Complaint submitted successfully! Your complaint ID is: " + savedComplaint.getComplaintId());
            return "redirect:/complaint";
        } catch (Exception e) {
            System.out.println("Error while submitting complaint: " + e.getMessage());
            model.addAttribute("error", e.getMessage());
            model.addAttribute("categories", ComplaintCategory.values());
            return "complaint";
        }
    }
}

