package com.pcmonitor.agent.dto;

public record LoginRequestDTO(
        String username,
        String password
) {}