package com.faiz.ItSupport.DTO;

import com.faiz.ItSupport.Entity.TicketStatus;
import java.time.LocalDateTime;
public record HistoryResponse(TicketStatus oldStatus, TicketStatus newStatus,
                              String changedBy, LocalDateTime changedAt) {}