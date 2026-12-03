package com.ipn.mx.email.controller;

import com.ipn.mx.email.dto.EmailResponse;
import com.ipn.mx.email.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.mail.MessagingException;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.io.IOException;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/email")
@Validated
@Tag(name = "Servicio de Correo Electrónico", description = "Endpoints para el envío de correos electrónicos con archivos adjuntos vía Gmail SMTP")
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    @Operation(
            summary = "Enviar correo electrónico con archivo adjunto",
            description = "Envía un correo electrónico utilizando Gmail SMTP (JavaMailSender + MimeMessageHelper) mediante una petición multipart/form-data con archivo adjunto obligatorio (PDF, imagen, etc.)."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Correo enviado exitosamente con su archivo adjunto",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = EmailResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetros inválidos o archivo adjunto faltante/vacío",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = EmailResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Error de autenticación SMTP o fallo al procesar el envío del correo",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = EmailResponse.class))
            )
    })
    @PostMapping(value = "/send", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmailResponse> sendEmail(
            @Parameter(description = "Correo electrónico del destinatario", example = "destinatario@gmail.com", required = true)
            @RequestParam("to") @NotBlank(message = "El destinatario es obligatorio") @Email(message = "Formato de correo inválido") String to,

            @Parameter(description = "Asunto del correo electrónico", example = "Prueba de envío Spring Boot 4", required = true)
            @RequestParam("subject") @NotBlank(message = "El asunto es obligatorio") String subject,

            @Parameter(description = "Cuerpo o mensaje del correo electrónico", example = "Hola, adjunto el archivo solicitado desde la API de Spring Boot.", required = true)
            @RequestParam("body") @NotBlank(message = "El cuerpo del mensaje es obligatorio") String body,

            @Parameter(
                    description = "Archivo adjunto obligatorio (PDF, PNG, JPG, DOCX, etc.)",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE, schema = @Schema(type = "string", format = "binary"))
            )
            @RequestPart("attachment") MultipartFile attachment
    ) throws MessagingException, IOException {

        String filename = emailService.sendEmailWithAttachment(to, subject, body, attachment);

        EmailResponse response = new EmailResponse(
                "OK",
                "Correo enviado exitosamente con archivo adjunto.",
                to,
                filename,
                LocalDateTime.now()
        );
        return ResponseEntity.ok(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<EmailResponse> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new EmailResponse("ERROR", ex.getMessage(), null, null, LocalDateTime.now())
        );
    }

    @ExceptionHandler({MessagingException.class, MailException.class, IOException.class})
    public ResponseEntity<EmailResponse> handleMailError(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new EmailResponse("ERROR", "No se pudo enviar el correo: " + ex.getMessage(), null, null, LocalDateTime.now())
        );
    }
}
