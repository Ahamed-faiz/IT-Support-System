package com.faiz.ItSupport.DTO;

import jakarta.validation.constraints.NotBlank;
public record CategoryRequest(@NotBlank String name) {}