package com.helpdesk.helpdesk_api.service;

import com.helpdesk.helpdesk_api.dto.TicketRequest;
import com.helpdesk.helpdesk_api.dto.TicketResponse;
import com.helpdesk.helpdesk_api.model.Estado;
import com.helpdesk.helpdesk_api.model.Ticket;
import com.helpdesk.helpdesk_api.model.Usuario;
import com.helpdesk.helpdesk_api.repository.TicketRepository;
import com.helpdesk.helpdesk_api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UsuarioRepository usuarioRepository;

    public TicketResponse crear(TicketRequest request, String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        LocalDateTime ahora = LocalDateTime.now();
        long horasSla = switch (request.getPrioridad()) {
            case ALTA -> 4;
            case MEDIA -> 24;
            case BAJA -> 72;
        };

        Ticket ticket = Ticket.builder()
                .titulo(request.getTitulo())
                .descripcion(request.getDescripcion())
                .prioridad(request.getPrioridad())
                .estado(Estado.ABIERTO)
                .creadoEn(ahora)
                .slaVenceEn(ahora.plusHours(horasSla))
                .creadoPor(usuario)
                .build();

        return toResponse(ticketRepository.save(ticket));
    }

    public List<TicketResponse> listarMios(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return ticketRepository.findByCreadoPor(usuario).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<TicketResponse> listarTodos() {
        return ticketRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public TicketResponse obtenerPorId(Long id, String email, boolean esSoporteOAdmin) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        boolean esDueno = ticket.getCreadoPor().getEmail().equals(email);

        if (!esDueno && !esSoporteOAdmin) {
            throw new AccessDeniedException("No tienes permiso para ver este ticket");
        }

        return toResponse(ticket);
    }

    public TicketResponse cambiarEstado(Long id, Estado nuevoEstado) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        ticket.setEstado(nuevoEstado);
        return toResponse(ticketRepository.save(ticket));
    }

    public List<TicketResponse> listarVencidos() {
        LocalDateTime ahora = LocalDateTime.now();
        return ticketRepository.findAll().stream()
                .filter(t -> t.getSlaVenceEn().isBefore(ahora) && t.getEstado() != Estado.RESUELTO)
                .map(this::toResponse)
                .toList();
    }

    private TicketResponse toResponse(Ticket ticket) {
        boolean vencido = ticket.getSlaVenceEn().isBefore(LocalDateTime.now())
                && ticket.getEstado() != Estado.RESUELTO;

        return new TicketResponse(
                ticket.getId(),
                ticket.getTitulo(),
                ticket.getDescripcion(),
                ticket.getPrioridad(),
                ticket.getEstado(),
                ticket.getCreadoEn(),
                ticket.getSlaVenceEn(),
                vencido,
                ticket.getCreadoPor().getEmail());
    }
}