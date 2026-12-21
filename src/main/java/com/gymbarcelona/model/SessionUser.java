package com.gymbarcelona.model;

public record SessionUser(int id, String username, String role) {
    public boolean isOwner() {
        return "OWNER".equalsIgnoreCase(role);
    }
}
