package com.helpdesk.helpdesk_api.repository;

import com.helpdesk.helpdesk_api.model.Ticket;
import com.helpdesk.helpdesk_api.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByCreadoPor(Usuario usuario);
}