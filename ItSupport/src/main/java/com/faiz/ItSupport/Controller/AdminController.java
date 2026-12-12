package com.faiz.ItSupport.Controller;

import com.faiz.ItSupport.DTO.*;
import com.faiz.ItSupport.Entity.Role;
import com.faiz.ItSupport.Entity.TicketStatus;
import com.faiz.ItSupport.Service.CategoryService;
import com.faiz.ItSupport.Service.DashboardService;
import com.faiz.ItSupport.Service.TicketService;
import com.faiz.ItSupport.Service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final TicketService ticketService;
    private final UserService userService;
    private final CategoryService categoryService;
    private final DashboardService dashboardService;

    public AdminController(TicketService ticketService, UserService userService,
                           CategoryService categoryService, DashboardService dashboardService) {
        this.ticketService = ticketService;
        this.userService = userService;
        this.categoryService = categoryService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public DashboardStats dashboard() { return dashboardService.stats(); }

    @GetMapping("/tickets")
    public List<TicketResponse> tickets(@RequestParam(required = false) TicketStatus status) {
        return ticketService.allTickets(status);
    }

    @PatchMapping("/tickets/{id}/assign")
    public TicketResponse assign(@PathVariable Long id, @Valid @RequestBody AssignTicketRequest req,
                                 Authentication auth) {
        return ticketService.assign(id, req.technicianId(), auth.getName());
    }

    @GetMapping("/users")
    public List<UserResponse> users(@RequestParam(required = false) Role role) {
        return userService.list(role);
    }

    @PostMapping("/technicians")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createTechnician(@Valid @RequestBody RegisterRequest req) {
        return userService.createUser(req, Role.TECHNICIAN);
    }

    @PatchMapping("/users/{id}/active")
    public UserResponse setActive(@PathVariable Long id, @RequestParam boolean value) {
        return userService.setActive(id, value);
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(@Valid @RequestBody CategoryRequest req) {
        return categoryService.create(req);
    }
}