package com.revconnect.model;

import java.time.LocalDateTime;

public class Post {

    private int postId;
    private int userId;
    private String content;
    private String hashtags;
    private boolean pinned;
    private LocalDateTime createdAt;
    private Integer originalPostId;   // null if normal post
    private Integer originalUserId;
    private String postType;


    public String getPostType() {
        return postType;
    }

    public void setPostType(String postType) {
        this.postType = postType;
    }

    public Post() {}

    public int getPostId() {
        return postId;
    }

    public void setPostId(int postId) {
        this.postId = postId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getHashtags() {
        return hashtags;
    }

    public void setHashtags(String hashtags) {
        this.hashtags = hashtags;
    }

    public boolean isPinned() {
        return pinned;
    }

    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }


    public Integer getOriginalPostId() {
        return originalPostId;
    }

    public void setOriginalPostId(Integer originalPostId) {
        this.originalPostId = originalPostId;
    }

    public Integer getOriginalUserId() {
        return originalUserId;
    }

    public void setOriginalUserId(Integer originalUserId) {
        this.originalUserId = originalUserId;
    }
}
