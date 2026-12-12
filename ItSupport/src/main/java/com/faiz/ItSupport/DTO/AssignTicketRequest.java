package com.faiz.ItSupport.DTO;

import jakarta.validation.constraints.NotNull;
public record AssignTicketRequest(@NotNull Long technicianId) {}