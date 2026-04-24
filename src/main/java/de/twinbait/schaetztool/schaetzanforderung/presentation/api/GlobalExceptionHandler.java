package de.twinbait.schaetztool.schaetzanforderung.presentation.api;

import de.twinbait.schaetztool.identitaet.domain.model.UngueltigeAnmeldedatenException;
import de.twinbait.schaetztool.projekt.domain.model.ProjektNichtGefundenException;
import de.twinbait.schaetztool.projekt.domain.model.ProjektZugriffVerweigertException;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.Instant;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({
            ProjektNichtGefundenException.class,
            SchaetzanforderungNichtGefundenException.class,
            SchaetzdurchfuehrungNichtGefundenException.class
    })
    public ResponseEntity<ErrorResponse> handleNichtGefunden(SchaetztoolDomainException ex) {
        return buildResponse(ex, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler({
            ProjektZugriffVerweigertException.class,
            SchaetzdurchfuehrungZugriffVerweigertException.class
    })
    public ResponseEntity<ErrorResponse> handleZugriffVerweigert(SchaetztoolDomainException ex) {
        return buildResponse(ex, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler({
            UngueltigerStatusuebergangException.class,
            SchaetzanforderungAbgeschlossenException.class,
            SchaetzdurchfuehrungArchiviertException.class
    })
    public ResponseEntity<ErrorResponse> handleKonflikt(SchaetztoolDomainException ex) {
        return buildResponse(ex, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(InviteLinkAbgelaufenException.class)
    public ResponseEntity<ErrorResponse> handleAbgelaufen(InviteLinkAbgelaufenException ex) {
        return buildResponse(ex, HttpStatus.GONE);
    }

    @ExceptionHandler({
            UngueltigeEingabeException.class,
            InviteLinkUngueltigException.class
    })
    public ResponseEntity<ErrorResponse> handleUngueltigeEingabe(SchaetztoolDomainException ex) {
        return buildResponse(ex, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UngueltigeAnmeldedatenException.class)
    public ResponseEntity<ErrorResponse> handleUngueltigeAnmeldedaten(UngueltigeAnmeldedatenException ex) {
        return buildResponse(ex, HttpStatus.UNAUTHORIZED);
    }

    private ResponseEntity<ErrorResponse> buildResponse(SchaetztoolDomainException ex, HttpStatus status) {
        var errorResponse = new ErrorResponse(
                ex.getFehlerCode(),
                ex.getMessage(),
                Instant.now()
        );
        return ResponseEntity.status(status).body(errorResponse);
    }
}
