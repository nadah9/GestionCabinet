    package com.example.GestionCabinet.user.service;

    import com.example.GestionCabinet.user.model.AppUser;
    import com.example.GestionCabinet.user.dto.UserDto;

    public interface UserService {
        void saveUser(UserDto userDto);
        AppUser findUserByEmail(String email);  // Correction ici
    }
