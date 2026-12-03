package com.ipn.mx.email.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Respuesta estructurada del servicio de envío de correos electrónicos")
public record EmailResponse(
        @Schema(description = "Estado de la operación", example = "OK")
        String status,

        @Schema(description = "Mensaje descriptivo del resultado", example = "Correo enviado exitosamente con archivo adjunto.")
        String message,

        @Schema(description = "Dirección de correo del destinatario", example = "destinatario@gmail.com")
        String recipient,

        @Schema(description = "Nombre del archivo adjunto enviado", example = "documento.pdf")
        String attachmentName,

        @Schema(description = "Fecha y hora de procesamiento de la solicitud")
        LocalDateTime timestamp
) {}
