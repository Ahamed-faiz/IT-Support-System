package com.faiz.ItSupport.Service;

import com.faiz.ItSupport.DTO.TicketResponse;
import com.faiz.ItSupport.DTO.*;
import com.faiz.ItSupport.Entity.*;
import com.faiz.ItSupport.Exception.BadRequestException;
import com.faiz.ItSupport.Exception.ResourceNotFoundException;
import com.faiz.ItSupport.Repository.CategoryRepository;
import com.faiz.ItSupport.Repository.TicketRepository;
import com.faiz.ItSupport.Repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public TicketService(TicketRepository ticketRepository, UserRepository userRepository,
                         CategoryRepository categoryRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    // ---------- Employee ----------

    @Transactional
    public TicketResponse create(CreateTicketRequest req, String email) {
        User user = findUser(email);
        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + req.categoryId()));

        Ticket ticket = new Ticket();
        ticket.setSubject(req.subject().trim());
        ticket.setDescription(req.description().trim());
        ticket.setCategory(category);
        ticket.setPriority(req.priority());
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setCreatedBy(user);                       // taken from login, not from the request
        ticket.addHistory(historyEntry(null, TicketStatus.OPEN, user));
        return toDetail(ticketRepository.save(ticket));
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> myTickets(String email) {
        User user = findUser(email);
        return ticketRepository.findByCreatedByIdOrderByCreatedAtDesc(user.getId())
                .stream().map(this::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicket(Long id, String email) {
        User user = findUser(email);
        Ticket ticket = findTicket(id);
        assertCanView(ticket, user);
        return toDetail(ticket);
    }

    @Transactional
    public TicketResponse addComment(Long id, String message, String email) {
        User user = findUser(email);
        Ticket ticket = findTicket(id);
        assertCanView(ticket, user);
        TicketComment comment = new TicketComment();
        comment.setAuthor(user);
        comment.setMessage(message.trim());
        ticket.addComment(comment);
        return toDetail(ticketRepository.save(ticket));
    }

    @Transactional
    public TicketResponse close(Long id, String email) {
        User user = findUser(email);
        Ticket ticket = findTicket(id);
        assertOwner(ticket, user);
        requireStatus(ticket, TicketStatus.RESOLVED);
        changeStatus(ticket, TicketStatus.CLOSED, user);
        return toDetail(ticket);
    }

    @Transactional
    public TicketResponse reopen(Long id, String email) {
        User user = findUser(email);
        Ticket ticket = findTicket(id);
        assertOwner(ticket, user);
        requireStatus(ticket, TicketStatus.RESOLVED, TicketStatus.CLOSED);
        changeStatus(ticket, TicketStatus.REOPENED, user);
        return toDetail(ticket);
    }

    // ---------- Technician ----------

    @Transactional(readOnly = true)
    public List<TicketResponse> assignedTickets(String email) {
        User tech = findUser(email);
        return ticketRepository.findByAssignedToIdOrderByCreatedAtDesc(tech.getId())
                .stream().map(this::toSummary).toList();
    }

    @Transactional
    public TicketResponse accept(Long id, String email) {
        User tech = findUser(email);
        Ticket ticket = findTicket(id);
        assertAssignedTo(ticket, tech);
        requireStatus(ticket, TicketStatus.ASSIGNED, TicketStatus.REOPENED);
        changeStatus(ticket, TicketStatus.IN_PROGRESS, tech);
        return toDetail(ticket);
    }

    @Transactional
    public TicketResponse resolve(Long id, String note, String email) {
        User tech = findUser(email);
        Ticket ticket = findTicket(id);
        assertAssignedTo(ticket, tech);
        requireStatus(ticket, TicketStatus.IN_PROGRESS);
        ticket.setResolutionNote(note.trim());
        changeStatus(ticket, TicketStatus.RESOLVED, tech);
        return toDetail(ticket);
    }

    // ---------- Admin ----------

    @Transactional(readOnly = true)
    public List<TicketResponse> allTickets(TicketStatus status) {
        List<Ticket> tickets = (status == null)
                ? ticketRepository.findAllByOrderByCreatedAtDesc()
                : ticketRepository.findByStatusOrderByCreatedAtDesc(status);
        return tickets.stream().map(this::toSummary).toList();
    }

    @Transactional
    public TicketResponse assign(Long id, Long technicianId, String adminEmail) {
        User admin = findUser(adminEmail);
        Ticket ticket = findTicket(id);
        requireStatus(ticket, TicketStatus.OPEN, TicketStatus.ASSIGNED, TicketStatus.REOPENED);

        User tech = userRepository.findById(technicianId)
                .orElseThrow(() -> new ResourceNotFoundException("Technician not found: " + technicianId));
        if (tech.getRole() != Role.TECHNICIAN || !tech.isActive()) {
            throw new BadRequestException("User is not an active technician");
        }
        ticket.setAssignedTo(tech);
        changeStatus(ticket, TicketStatus.ASSIGNED, admin);
        return toDetail(ticket);
    }

    // ---------- Helpers ----------

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Ticket findTicket(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found: " + id));
    }

    private void assertCanView(Ticket t, User u) {
        boolean admin = u.getRole() == Role.ADMIN;
        boolean owner = t.getCreatedBy().getId().equals(u.getId());
        boolean assigned = t.getAssignedTo() != null && t.getAssignedTo().getId().equals(u.getId());
        if (!(admin || owner || assigned)) {
            throw new AccessDeniedException("You cannot access this ticket");
        }
    }

    private void assertOwner(Ticket t, User u) {
        if (!t.getCreatedBy().getId().equals(u.getId())) {
            throw new AccessDeniedException("Only the ticket creator can do this");
        }
    }

    private void assertAssignedTo(Ticket t, User u) {
        if (t.getAssignedTo() == null || !t.getAssignedTo().getId().equals(u.getId())) {
            throw new AccessDeniedException("This ticket is not assigned to you");
        }
    }

    private void requireStatus(Ticket t, TicketStatus... allowed) {
        for (TicketStatus s : allowed) {
            if (t.getStatus() == s) return;
        }
        throw new BadRequestException("Action not allowed while ticket is " + t.getStatus());
    }

    private void changeStatus(Ticket t, TicketStatus newStatus, User by) {
        t.addHistory(historyEntry(t.getStatus(), newStatus, by));
        t.setStatus(newStatus);
    }

    private TicketHistory historyEntry(TicketStatus from, TicketStatus to, User by) {
        TicketHistory h = new TicketHistory();
        h.setOldStatus(from);
        h.setNewStatus(to);
        h.setChangedBy(by);
        return h;
    }

    private TicketResponse toSummary(Ticket t) {
        return map(t, List.of(), List.of());
    }

    private TicketResponse toDetail(Ticket t) {
        List<CommentResponse> comments = t.getComments().stream()
                .map(c -> new CommentResponse(c.getId(), c.getAuthor().getFullName(),
                        c.getMessage(), c.getCreatedAt())).toList();
        List<HistoryResponse> history = t.getHistory().stream()
                .map(h -> new HistoryResponse(h.getOldStatus(), h.getNewStatus(),
                        h.getChangedBy().getFullName(), h.getChangedAt())).toList();
        return map(t, comments, history);
    }

    private TicketResponse map(Ticket t, List<CommentResponse> comments, List<HistoryResponse> history) {
        return new TicketResponse(t.getId(), t.getSubject(), t.getDescription(),
                t.getCategory().getName(), t.getPriority(), t.getStatus(),
                t.getCreatedBy().getFullName(),
                t.getAssignedTo() == null ? null : t.getAssignedTo().getFullName(),
                t.getResolutionNote(), t.getCreatedAt(), t.getUpdatedAt(), comments, history);
    }
}