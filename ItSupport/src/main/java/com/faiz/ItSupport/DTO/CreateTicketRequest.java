package com.faiz.ItSupport.DTO;

import com.faiz.ItSupport.Entity.Priority;
import jakarta.validation.constraints.*;

public record CreateTicketRequest(
        @NotBlank @Size(max = 150) String subject,
        @NotBlank @Size(max = 2000) String description,
        @NotNull Long categoryId,
        @NotNull Priority priority) {}