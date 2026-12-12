package com.faiz.ItSupport.Controller;


import com.faiz.ItSupport.DTO.CommentRequest;
import com.faiz.ItSupport.DTO.CreateTicketRequest;
import com.faiz.ItSupport.DTO.TicketResponse;
import com.faiz.ItSupport.Service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) { this.ticketService = ticketService; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse create(@Valid @RequestBody CreateTicketRequest req, Authentication auth) {
        return ticketService.create(req, auth.getName());
    }

    @GetMapping("/my")
    public List<TicketResponse> myTickets(Authentication auth) {
        return ticketService.myTickets(auth.getName());
    }

    @GetMapping("/{id}")
    public TicketResponse get(@PathVariable Long id, Authentication auth) {
        return ticketService.getTicket(id, auth.getName());
    }

    @PostMapping("/{id}/comments")
    public TicketResponse comment(@PathVariable Long id, @Valid @RequestBody CommentRequest req,
                                  Authentication auth) {
        return ticketService.addComment(id, req.message(), auth.getName());
    }

    @PatchMapping("/{id}/close")
    public TicketResponse close(@PathVariable Long id, Authentication auth) {
        return ticketService.close(id, auth.getName());
    }

    @PatchMapping("/{id}/reopen")
    public TicketResponse reopen(@PathVariable Long id, Authentication auth) {
        return ticketService.reopen(id, auth.getName());
    }
}