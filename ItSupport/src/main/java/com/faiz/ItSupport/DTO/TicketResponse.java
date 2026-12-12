package com.faiz.ItSupport.DTO;


import com.faiz.ItSupport.Entity.Priority;
import com.faiz.ItSupport.Entity.TicketStatus;
import java.time.LocalDateTime;
import java.util.List;

public record TicketResponse(Long id, String subject, String description, String category,
                             Priority priority, TicketStatus status, String createdBy,
                             String assignedTo, String resolutionNote,
                             LocalDateTime createdAt, LocalDateTime updatedAt,
                             List<CommentResponse> comments, List<HistoryResponse> history) {}