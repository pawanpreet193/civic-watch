package com.example.ap.projects.civic_watch.serviceImpl;

import com.example.ap.projects.civic_watch.dto.UserDTO;
import com.example.ap.projects.civic_watch.entity.User;
import com.example.ap.projects.civic_watch.exceptionHandling.UserAccountAlreadyExistsException;
import com.example.ap.projects.civic_watch.repository.UserRepository;
import com.example.ap.projects.civic_watch.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    @Override
    public UserDTO registerUser(UserDTO userDTO) {

        String email = userDTO.getEmail();
        if(userRepository.findByEmail(email).isPresent()){
            throw new UserAccountAlreadyExistsException("user already exists with given email");
        }

        String contactNum = userDTO.getContactNumber();
        if(userRepository.findUserByContactNumber(contactNum).isPresent()){
            throw new UserAccountAlreadyExistsException("user already exists with given contact number");
        }

        String username = userDTO.getUsername();
        if(userRepository.findUserByUsername(username).isPresent()){
            throw new UserAccountAlreadyExistsException("user already exists with given username");
        }
        
        // Hash the password before saving
        String plainPassword = userDTO.getPasswordHash();
        String hashedPassword = passwordEncoder.encode(plainPassword);
        userDTO.setPasswordHash(hashedPassword);
        
        User user = modelMapper.map(userDTO, User.class);
        User savedUser = userRepository.save(user);
        return modelMapper.map(savedUser, UserDTO.class);
    }
}
