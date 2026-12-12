package com.faiz.ItSupport.Controller;


import com.faiz.ItSupport.DTO.ResolveRequest;
import com.faiz.ItSupport.DTO.TicketResponse;
import com.faiz.ItSupport.Service.TicketService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/technician/tickets")
public class TechnicianController {

    private final TicketService ticketService;

    public TechnicianController(TicketService ticketService) { this.ticketService = ticketService; }

    @GetMapping
    public List<TicketResponse> assigned(Authentication auth) {
        return ticketService.assignedTickets(auth.getName());
    }

    @PatchMapping("/{id}/accept")
    public TicketResponse accept(@PathVariable Long id, Authentication auth) {
        return ticketService.accept(id, auth.getName());
    }

    @PatchMapping("/{id}/resolve")
    public TicketResponse resolve(@PathVariable Long id, @Valid @RequestBody ResolveRequest req,
                                  Authentication auth) {
        return ticketService.resolve(id, req.note(), auth.getName());
    }
}