package com.health.tools.userservice.application.dto;

import java.util.List;

public record AuthenticatedUserProfile(
        String subject,
        String email,
        String name,
        List<String> roles) {
}
