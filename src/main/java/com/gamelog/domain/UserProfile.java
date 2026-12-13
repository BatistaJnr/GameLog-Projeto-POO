package com.gamelog.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_profile")
public class UserProfile {

    @Id
    private Long id;

    @Column(nullable = false, length = 80)
    private String displayName;

    @Column(length = 60)
    private String tag;

    @Column(length = 300)
    private String bio;

    @Column(length = 500)
    private String avatar;

    public UserProfile() {
    }

    public UserProfile(Long id, String displayName, String tag, String bio, String avatar) {
        this.id = id;
        this.displayName = displayName;
        this.tag = tag;
        this.bio = bio;
        this.avatar = avatar;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
}