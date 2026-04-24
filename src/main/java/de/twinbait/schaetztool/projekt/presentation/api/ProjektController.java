package de.twinbait.schaetztool.projekt.presentation.api;

import de.twinbait.schaetztool.identitaet.infrastructure.security.SchaetztoolUserDetails;
import de.twinbait.schaetztool.projekt.application.port.in.*;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projekte")
public class ProjektController {

    private final ProjektErstellenUseCase projektErstellenUseCase;
    private final ProjektBearbeitenUseCase projektBearbeitenUseCase;
    private final ProjektLoeschenUseCase projektLoeschenUseCase;
    private final ProjekteAbfragenUseCase projekteAbfragenUseCase;

    public ProjektController(ProjektErstellenUseCase projektErstellenUseCase,
                             ProjektBearbeitenUseCase projektBearbeitenUseCase,
                             ProjektLoeschenUseCase projektLoeschenUseCase,
                             ProjekteAbfragenUseCase projekteAbfragenUseCase) {
        this.projektErstellenUseCase = projektErstellenUseCase;
        this.projektBearbeitenUseCase = projektBearbeitenUseCase;
        this.projektLoeschenUseCase = projektLoeschenUseCase;
        this.projekteAbfragenUseCase = projekteAbfragenUseCase;
    }

    @PostMapping
    public ResponseEntity<ProjektErstellenResponse> erstellen(
            @RequestBody ProjektErstellenRequest request,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        var command = new ProjektErstellenCommand(
                request.name(), request.beschreibung(), request.kunde(), user.getBenutzerId());
        var projektId = projektErstellenUseCase.erstellen(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ProjektErstellenResponse(projektId.wert()));
    }

    @GetMapping
    public ResponseEntity<List<ProjektUebersichtResponse>> auflisten(
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        var projekte = projekteAbfragenUseCase.alleFuer(user.getBenutzerId());
        var response = projekte.stream()
                .map(p -> new ProjektUebersichtResponse(
                        p.id().wert(), p.name(), p.beschreibung(), p.kunde(), p.erstelltAm().toString()))
                .toList();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> bearbeiten(
            @PathVariable UUID id,
            @RequestBody ProjektBearbeitenRequest request,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        var command = new ProjektBearbeitenCommand(
                new ProjektId(id), request.name(), request.beschreibung(), request.kunde(), user.getBenutzerId());
        projektBearbeitenUseCase.bearbeiten(command);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> loeschen(
            @PathVariable UUID id,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        projektLoeschenUseCase.loeschen(new ProjektId(id), user.getBenutzerId());
        return ResponseEntity.noContent().build();
    }
}
