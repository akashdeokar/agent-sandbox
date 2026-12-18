package com.agentsandbox.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "app_user")
public class AppUser extends BaseEntity {

    @Column(name = "google_id", nullable = false, unique = true)
    private String googleId;

    @Column(name = "email")
    private String email;

    @Column(name = "name")
    private String name;

    public AppUser() {}

    public AppUser(String googleId, String email, String name) {
        this.googleId = googleId;
        this.email = email;
        this.name = name;
    }

    public void updateProfile(String email, String name) {
        this.email = email;
        this.name = name;
    }
}
