package com.example.GestionCabinet.user.service;

import com.example.GestionCabinet.user.dto.UserDto;
import com.example.GestionCabinet.user.model.AppUser;
import com.example.GestionCabinet.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void saveUser(UserDto userDto) {
        try {
            AppUser appUser = new AppUser();
            appUser.setName(userDto.getName());
            appUser.setEmail(userDto.getEmail());
            appUser.setPassword(passwordEncoder.encode(userDto.getPassword()));

            System.out.println("Saving user: " + userDto.getEmail());
            userRepository.save(appUser);
            System.out.println("User saved successfully with email: " + appUser.getEmail());
        } catch (Exception e) {
            System.err.println("Error occurred while saving user: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public AppUser findUserByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);  // ✅ Correction ici
    }
}
