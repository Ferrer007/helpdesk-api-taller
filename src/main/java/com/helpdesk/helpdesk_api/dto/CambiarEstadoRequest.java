package com.helpdesk.helpdesk_api.dto;

import com.helpdesk.helpdesk_api.model.Estado;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CambiarEstadoRequest {

    @NotNull(message = "El estado es obligatorio")
    private Estado estado;
}