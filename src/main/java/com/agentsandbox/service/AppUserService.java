package com.agentsandbox.service;

import com.agentsandbox.entity.AppUser;
import com.agentsandbox.repository.AppUserRepository;
import org.springframework.stereotype.Service;

@Service
public class AppUserService {

    private final AppUserRepository appUserRepository;

    public AppUserService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    public AppUser findOrCreate(String googleId, String email, String name) {
        return appUserRepository.findByGoogleId(googleId)
                .map(user -> {
                    user.updateProfile(email, name);
                    return user;
                })
                .orElseGet(() -> appUserRepository.save(new AppUser(googleId, email, name)));
    }
}
