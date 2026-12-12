package com.faiz.ItSupport.DTO;

import jakarta.validation.constraints.*;
public record CommentRequest(@NotBlank @Size(max = 1000) String message) {}