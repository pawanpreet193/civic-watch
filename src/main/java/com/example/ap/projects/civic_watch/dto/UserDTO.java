package com.example.ap.projects.civic_watch.dto;

import com.example.ap.projects.civic_watch.utils.Userrole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;
    
    @NotBlank(message = "Username is required")
    private String username;
    
    private String contactNumber;
    
    @NotNull(message = "Role is required")
    private Userrole userrole;
    
    private String passwordHash;

}
