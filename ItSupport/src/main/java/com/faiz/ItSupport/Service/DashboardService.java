package com.faiz.ItSupport.Service;


import com.faiz.ItSupport.DTO.DashboardStats;
import com.faiz.ItSupport.Entity.Role;
import com.faiz.ItSupport.Entity.TicketStatus;
import com.faiz.ItSupport.Repository.TicketRepository;
import com.faiz.ItSupport.Repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public DashboardService(TicketRepository ticketRepository, UserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    public DashboardStats stats() {
        return new DashboardStats(
                ticketRepository.count(),
                ticketRepository.countByStatus(TicketStatus.OPEN),
                ticketRepository.countByStatus(TicketStatus.ASSIGNED),
                ticketRepository.countByStatus(TicketStatus.IN_PROGRESS),
                ticketRepository.countByStatus(TicketStatus.RESOLVED),
                ticketRepository.countByStatus(TicketStatus.CLOSED),
                ticketRepository.countByStatus(TicketStatus.REOPENED),
                userRepository.countByRole(Role.EMPLOYEE),
                userRepository.countByRole(Role.TECHNICIAN));
    }
}