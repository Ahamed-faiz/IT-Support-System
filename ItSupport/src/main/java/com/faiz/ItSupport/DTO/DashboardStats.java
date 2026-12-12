package com.faiz.ItSupport.DTO;


public record DashboardStats(long totalTickets, long open, long assigned, long inProgress,
                             long resolved, long closed, long reopened,
                             long totalEmployees, long totalTechnicians) {}