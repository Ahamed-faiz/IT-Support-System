package com.faiz.ItSupport.DTO;

import jakarta.validation.constraints.*;
public record ResolveRequest(@NotBlank @Size(max = 2000) String note) {}