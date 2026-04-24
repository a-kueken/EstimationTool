package de.twinbait.schaetztool.schaetzanforderung.presentation.api;

import de.twinbait.schaetztool.schaetzanforderung.application.port.in.SchaetzdurchfuehrungAbfragenUseCase;
import de.twinbait.schaetztool.schaetzanforderung.application.port.in.SchaetzdurchfuehrungBearbeitenUseCase;
import de.twinbait.schaetztool.schaetzanforderung.application.port.in.SchaetzwertEintragenCommand;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
public class SchaetzdurchfuehrungController {

    private final SchaetzdurchfuehrungAbfragenUseCase abfragenUseCase;
    private final SchaetzdurchfuehrungBearbeitenUseCase bearbeitenUseCase;

    public SchaetzdurchfuehrungController(
            SchaetzdurchfuehrungAbfragenUseCase abfragenUseCase,
            SchaetzdurchfuehrungBearbeitenUseCase bearbeitenUseCase) {
        this.abfragenUseCase = abfragenUseCase;
        this.bearbeitenUseCase = bearbeitenUseCase;
    }

    @GetMapping("/api/invite/{token}")
    public ResponseEntity<SchaetzdurchfuehrungResponse> fuerInviteToken(@PathVariable String token) {
        var details = abfragenUseCase.fuerInviteToken(new InviteLinkToken(token));
        return ResponseEntity.ok(SchaetzdurchfuehrungResponse.from(details));
    }

    @PutMapping("/api/schaetzdurchfuehrungen/{id}/schaetzwerte")
    public ResponseEntity<Void> schaetzwertEintragen(
            @PathVariable UUID id,
            @RequestBody SchaetzwertRequest request) {
        var command = new SchaetzwertEintragenCommand(
                new SchaetzdurchfuehrungId(id),
                new AnforderungId(request.anforderungId()),
                new Personentage(request.wert()),
                request.kommentar());
        bearbeitenUseCase.schaetzwertEintragen(command);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/api/schaetzdurchfuehrungen/{id}/abschliessen")
    public ResponseEntity<Void> abschliessen(@PathVariable UUID id) {
        bearbeitenUseCase.abschliessen(new SchaetzdurchfuehrungId(id));
        return ResponseEntity.ok().build();
    }

    @PostMapping("/api/schaetzdurchfuehrungen/{id}/wiedereroeffnen")
    public ResponseEntity<Void> wiedereroeffnen(@PathVariable UUID id) {
        bearbeitenUseCase.wiedereroeffnen(new SchaetzdurchfuehrungId(id));
        return ResponseEntity.ok().build();
    }
}
