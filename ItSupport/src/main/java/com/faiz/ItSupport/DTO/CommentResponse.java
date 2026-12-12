package com.faiz.ItSupport.DTO;

import java.time.LocalDateTime;
public record CommentResponse(Long id, String author, String message, LocalDateTime createdAt) {}