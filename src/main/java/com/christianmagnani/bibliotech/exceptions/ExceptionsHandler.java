package com.christianmagnani.bibliotech.exceptions;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.springframework.data.core.PropertyReferenceException;
import tools.jackson.databind.exc.InvalidFormatException;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.christianmagnani.bibliotech.payloads.ErrorDTO;
import com.christianmagnani.bibliotech.payloads.ErrorWithFieldsDTO;

@RestControllerAdvice
public class ExceptionsHandler {

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorDTO handleNotFound(NotFoundException ex) {
        return new ErrorDTO(ex.getMessage(), LocalDateTime.now(), 404);
    }

    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorDTO handleUnauthorized(UnauthorizedException ex) {
        return new ErrorDTO(ex.getMessage(), LocalDateTime.now(), 401);
    }

    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorDTO handleForbidden(ForbiddenException ex) {
        return new ErrorDTO(ex.getMessage(), LocalDateTime.now(), 403);
    }

    /**
     * Lanciata da Spring Security quando una @PreAuthorize nega l'accesso.
     * Senza questo handler finirebbe nel generico e darebbe 500 invece di 403.
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorDTO handleAccessDenied(AccessDeniedException ex) {
        return new ErrorDTO("Non hai i permessi necessari per questa operazione",
                LocalDateTime.now(), 403);
    }

    /** Content-Type sbagliato: tipico di un upload mandato senza multipart/form-data. */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    public ErrorDTO handleWrongMediaType(HttpMediaTypeNotSupportedException ex) {
        return new ErrorDTO("Content-Type non supportato per questo endpoint. "
                + "Gli upload richiedono multipart/form-data con un campo 'file'",
                LocalDateTime.now(), 415);
    }

    /** Upload senza il campo 'file' nel multipart. */
    @ExceptionHandler(MissingServletRequestPartException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDTO handleMissingPart(MissingServletRequestPartException ex) {
        return new ErrorDTO("Manca la parte '" + ex.getRequestPartName()
                + "' nella richiesta multipart/form-data", LocalDateTime.now(), 400);
    }

    /** File oltre il limite configurato in application.properties. */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    public ErrorDTO handleTooLarge(MaxUploadSizeExceededException ex) {
        return new ErrorDTO("Il file supera la dimensione massima consentita di 5 MB",
                LocalDateTime.now(), 413);
    }

    @ExceptionHandler(ExternalServiceException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ErrorDTO handleExternalService(ExternalServiceException ex) {
        return new ErrorDTO(ex.getMessage(), LocalDateTime.now(), 502);
    }

    @ExceptionHandler(BadRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDTO handleBadRequest(BadRequestException ex) {
        return new ErrorDTO(ex.getMessage(), LocalDateTime.now(), 400);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorWithFieldsDTO handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
        .forEach(error -> errors.merge(error.getField(), error.getDefaultMessage(), (vecchio, nuovo) -> vecchio + ". " + nuovo));
        return new ErrorWithFieldsDTO("Dati non validi", LocalDateTime.now(), 400, errors);
    }

        // id, path variable o query param con formato sbagliato
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDTO handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return new ErrorDTO("Il parametro '" + ex.getName() + "' non ha un formato valido: '"
                + ex.getValue() + "'", LocalDateTime.now(), 400);
    }

    // JSON malformato, oppure body assente
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDTO handleUnreadableBody(HttpMessageNotReadableException ex) {
        // caso piu' frequente: un valore non ammesso per un enum o un tipo sbagliato
        if (ex.getCause() instanceof InvalidFormatException cause) {
            String field = cause.getPath().isEmpty()
                    ? "sconosciuto"
                    : cause.getPath().get(cause.getPath().size() - 1).getPropertyName();

            String message = "Il valore '" + cause.getValue()
                    + "' non è ammesso per il campo '" + field + "'";

            if (cause.getTargetType() != null && cause.getTargetType().isEnum())
                message += ". Valori ammessi: "
                        + Arrays.toString(cause.getTargetType().getEnumConstants());

            return new ErrorDTO(message, LocalDateTime.now(), 400);
        }
        return new ErrorDTO("Il corpo della richiesta è assente o non è un JSON valido",
                LocalDateTime.now(), 400);
    }

    // sortBy che punta a un campo inesistente
    @ExceptionHandler(PropertyReferenceException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorDTO handleBadSort(PropertyReferenceException ex) {
        return new ErrorDTO("Il campo di ordinamento '" + ex.getPropertyName()
                + "' non esiste", LocalDateTime.now(), 400);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorDTO handleGeneric(Exception ex) {
        ex.printStackTrace();
        return new ErrorDTO("Errore interno del server", LocalDateTime.now(), 500);
    }
}