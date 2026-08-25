package com.helpdesk.helpdesk_api.controller;

import com.helpdesk.helpdesk_api.dto.CambiarEstadoRequest;
import com.helpdesk.helpdesk_api.dto.TicketRequest;
import com.helpdesk.helpdesk_api.dto.TicketResponse;
import com.helpdesk.helpdesk_api.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    private boolean esSoporteOAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SOPORTE") || a.getAuthority().equals("ROLE_ADMIN"));
    }

    @PostMapping
    public ResponseEntity<TicketResponse> crear(@Valid @RequestBody TicketRequest request,
            Authentication authentication) {
        TicketResponse response = ticketService.crear(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/mios")
    public ResponseEntity<List<TicketResponse>> listarMios(Authentication authentication) {
        return ResponseEntity.ok(ticketService.listarMios(authentication.getName()));
    }

    @GetMapping
    public ResponseEntity<List<TicketResponse>> listarTodos() {
        return ResponseEntity.ok(ticketService.listarTodos());
    }

    @GetMapping("/vencidos")
    public ResponseEntity<List<TicketResponse>> listarVencidos() {
        return ResponseEntity.ok(ticketService.listarVencidos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> obtener(@PathVariable Long id, Authentication authentication) {
        TicketResponse response = ticketService.obtenerPorId(id, authentication.getName(),
                esSoporteOAdmin(authentication));
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<TicketResponse> cambiarEstado(@PathVariable Long id,
            @Valid @RequestBody CambiarEstadoRequest request) {
        return ResponseEntity.ok(ticketService.cambiarEstado(id, request.getEstado()));
    }
}