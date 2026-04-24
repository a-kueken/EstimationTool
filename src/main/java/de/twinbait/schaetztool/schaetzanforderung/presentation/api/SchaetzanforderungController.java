package de.twinbait.schaetztool.schaetzanforderung.presentation.api;

import de.twinbait.schaetztool.identitaet.infrastructure.security.SchaetztoolUserDetails;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.schaetzanforderung.application.port.in.*;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
public class SchaetzanforderungController {

    private final SchaetzanforderungErstellenUseCase erstellenUseCase;
    private final SchaetzanforderungBearbeitenUseCase bearbeitenUseCase;
    private final SchaetzanforderungLoeschenUseCase loeschenUseCase;
    private final SchaetzanforderungenAbfragenUseCase abfragenUseCase;
    private final AnforderungsgruppeVerwaltenUseCase gruppeVerwaltenUseCase;
    private final AnforderungVerwaltenUseCase anforderungVerwaltenUseCase;
    private final SchaetzerZuweisenUseCase schaetzerZuweisenUseCase;
    private final SchaetzungStartenUseCase startenUseCase;
    private final SchaetzungManuellAbschliessenUseCase manuellAbschliessenUseCase;
    private final SchaetzungFinalisierenUseCase finalisierenUseCase;
    private final SchaetzanforderungExportierenUseCase exportierenUseCase;
    private final SchaetzerStatusAbfragenUseCase schaetzerStatusUseCase;
    private final KonsolidierungAbfragenUseCase konsolidierungUseCase;

    public SchaetzanforderungController(
            SchaetzanforderungErstellenUseCase erstellenUseCase,
            SchaetzanforderungBearbeitenUseCase bearbeitenUseCase,
            SchaetzanforderungLoeschenUseCase loeschenUseCase,
            SchaetzanforderungenAbfragenUseCase abfragenUseCase,
            AnforderungsgruppeVerwaltenUseCase gruppeVerwaltenUseCase,
            AnforderungVerwaltenUseCase anforderungVerwaltenUseCase,
            SchaetzerZuweisenUseCase schaetzerZuweisenUseCase,
            SchaetzungStartenUseCase startenUseCase,
            SchaetzungManuellAbschliessenUseCase manuellAbschliessenUseCase,
            SchaetzungFinalisierenUseCase finalisierenUseCase,
            SchaetzanforderungExportierenUseCase exportierenUseCase,
            SchaetzerStatusAbfragenUseCase schaetzerStatusUseCase,
            KonsolidierungAbfragenUseCase konsolidierungUseCase) {
        this.erstellenUseCase = erstellenUseCase;
        this.bearbeitenUseCase = bearbeitenUseCase;
        this.loeschenUseCase = loeschenUseCase;
        this.abfragenUseCase = abfragenUseCase;
        this.gruppeVerwaltenUseCase = gruppeVerwaltenUseCase;
        this.anforderungVerwaltenUseCase = anforderungVerwaltenUseCase;
        this.schaetzerZuweisenUseCase = schaetzerZuweisenUseCase;
        this.startenUseCase = startenUseCase;
        this.manuellAbschliessenUseCase = manuellAbschliessenUseCase;
        this.finalisierenUseCase = finalisierenUseCase;
        this.exportierenUseCase = exportierenUseCase;
        this.schaetzerStatusUseCase = schaetzerStatusUseCase;
        this.konsolidierungUseCase = konsolidierungUseCase;
    }

    @PostMapping("/api/projekte/{projektId}/schaetzanforderungen")
    public ResponseEntity<SchaetzanforderungErstellenResponse> erstellen(
            @PathVariable UUID projektId,
            @RequestBody SchaetzanforderungErstellenRequest request,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        var command = new SchaetzanforderungErstellenCommand(
                new ProjektId(projektId), user.getBenutzerId(), request.bezeichnung());
        var id = erstellenUseCase.erstellen(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new SchaetzanforderungErstellenResponse(id.wert()));
    }

    @GetMapping("/api/projekte/{projektId}/schaetzanforderungen")
    public ResponseEntity<List<SchaetzanforderungUebersichtResponse>> auflisten(
            @PathVariable UUID projektId,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        var liste = abfragenUseCase.alleFuerProjekt(new ProjektId(projektId), user.getBenutzerId());
        var response = liste.stream()
                .map(sa -> new SchaetzanforderungUebersichtResponse(
                        sa.getId().wert(), sa.getBezeichnung(), sa.getStatus().name(), sa.getErstelltAm().toString()))
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/schaetzanforderungen/{id}")
    public ResponseEntity<SchaetzanforderungDetailResponse> detail(
            @PathVariable UUID id,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        var sa = abfragenUseCase.findeMitId(new SchaetzanforderungId(id), user.getBenutzerId());
        var gruppen = sa.getGruppen().stream()
                .map(g -> new SchaetzanforderungDetailResponse.GruppeResponse(
                        g.getId().wert(),
                        g.getBezeichnung(),
                        g.getBeschreibung(),
                        g.getReihenfolge(),
                        g.getAnforderungen().stream()
                                .map(a -> new SchaetzanforderungDetailResponse.AnforderungResponse(
                                        a.getId().wert(),
                                        a.getBezeichnung(),
                                        a.getBeschreibung(),
                                        a.getReihenfolge(),
                                        a.getFinalerWert() != null ? a.getFinalerWert().wert() : null))
                                .toList()))
                .toList();
        var emails = sa.getSchaetzerEmails().stream().map(EmailAdresse::wert).toList();
        return ResponseEntity.ok(new SchaetzanforderungDetailResponse(
                sa.getId().wert(), sa.getBezeichnung(), sa.getStatus().name(),
                sa.getErstelltAm().toString(), gruppen, emails));
    }

    @PutMapping("/api/schaetzanforderungen/{id}")
    public ResponseEntity<Void> bearbeiten(
            @PathVariable UUID id,
            @RequestBody SchaetzanforderungBearbeitenRequest request,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        var command = new SchaetzanforderungBearbeitenCommand(
                new SchaetzanforderungId(id), user.getBenutzerId(), request.bezeichnung());
        bearbeitenUseCase.bearbeiten(command);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/api/schaetzanforderungen/{id}")
    public ResponseEntity<Void> loeschen(
            @PathVariable UUID id,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        loeschenUseCase.loeschen(new SchaetzanforderungId(id), user.getBenutzerId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/schaetzanforderungen/{id}/gruppen")
    public ResponseEntity<GruppeErstellenResponse> gruppeErstellen(
            @PathVariable UUID id,
            @RequestBody GruppeErstellenRequest request,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        var command = new AnforderungsgruppeErstellenCommand(
                new SchaetzanforderungId(id), user.getBenutzerId(),
                request.bezeichnung(), request.beschreibung(), request.reihenfolge());
        var gruppeId = gruppeVerwaltenUseCase.gruppeErstellen(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new GruppeErstellenResponse(gruppeId.wert()));
    }

    @PostMapping("/api/schaetzanforderungen/{id}/gruppen/{gid}/anforderungen")
    public ResponseEntity<AnforderungErstellenResponse> anforderungErstellen(
            @PathVariable UUID id,
            @PathVariable UUID gid,
            @RequestBody AnforderungErstellenRequest request,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        var command = new AnforderungErstellenCommand(
                new SchaetzanforderungId(id), new AnforderungsgruppeId(gid), user.getBenutzerId(),
                request.bezeichnung(), request.beschreibung(), request.reihenfolge());
        var anforderungId = anforderungVerwaltenUseCase.anforderungErstellen(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AnforderungErstellenResponse(anforderungId.wert()));
    }

    @PutMapping("/api/schaetzanforderungen/{saId}/gruppen/{gid}")
    public ResponseEntity<Void> gruppeBearbeiten(
            @PathVariable UUID saId,
            @PathVariable UUID gid,
            @RequestBody GruppeErstellenRequest request,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        var command = new AnforderungsgruppeBearbeitenCommand(
                new AnforderungsgruppeId(gid), new SchaetzanforderungId(saId), user.getBenutzerId(),
                request.bezeichnung(), request.beschreibung());
        gruppeVerwaltenUseCase.gruppeBearbeiten(command);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/api/schaetzanforderungen/{saId}/gruppen/{gid}")
    public ResponseEntity<Void> gruppeLoeschen(
            @PathVariable UUID saId,
            @PathVariable UUID gid,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        gruppeVerwaltenUseCase.gruppeLoeschen(new AnforderungsgruppeId(gid));
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/api/schaetzanforderungen/{saId}/gruppen/{gid}/anforderungen/{aid}")
    public ResponseEntity<Void> anforderungBearbeiten(
            @PathVariable UUID saId,
            @PathVariable UUID gid,
            @PathVariable UUID aid,
            @RequestBody AnforderungErstellenRequest request,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        var command = new AnforderungBearbeitenCommand(
                new AnforderungId(aid), new SchaetzanforderungId(saId), user.getBenutzerId(),
                request.bezeichnung(), request.beschreibung());
        anforderungVerwaltenUseCase.anforderungBearbeiten(command);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/api/schaetzanforderungen/{saId}/anforderungen/{aid}")
    public ResponseEntity<Void> anforderungLoeschen(
            @PathVariable UUID saId,
            @PathVariable UUID aid,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        anforderungVerwaltenUseCase.anforderungLoeschen(new AnforderungId(aid));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/schaetzanforderungen/{id}/schaetzer")
    public ResponseEntity<Void> schaetzerHinzufuegen(
            @PathVariable UUID id,
            @RequestBody SchaetzerHinzufuegenRequest request,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        var emails = request.emails().stream().map(EmailAdresse::new).toList();
        schaetzerZuweisenUseCase.schaetzerHinzufuegen(new SchaetzanforderungId(id), emails);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/api/schaetzanforderungen/{id}/starten")
    public ResponseEntity<Void> starten(
            @PathVariable UUID id,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        startenUseCase.starten(new SchaetzanforderungId(id), user.getBenutzerId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/api/schaetzanforderungen/{id}/manuell-abschliessen")
    public ResponseEntity<Void> manuellAbschliessen(
            @PathVariable UUID id,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        manuellAbschliessenUseCase.manuellAbschliessen(new SchaetzanforderungId(id), user.getBenutzerId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/api/schaetzanforderungen/{id}/finalisieren")
    public ResponseEntity<Void> finalisieren(
            @PathVariable UUID id,
            @RequestBody FinalisierenRequest request,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        Map<AnforderungId, Personentage> finaleWerte = request.finaleWerte().entrySet().stream()
                .collect(Collectors.toMap(
                        e -> new AnforderungId(e.getKey()),
                        e -> new Personentage(e.getValue())));
        var command = new FinaleWerteCommand(new SchaetzanforderungId(id), user.getBenutzerId(), finaleWerte);
        finalisierenUseCase.finaleWerteEintragen(command);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/api/schaetzanforderungen/{id}/abschliessen")
    public ResponseEntity<Void> abschliessen(
            @PathVariable UUID id,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        finalisierenUseCase.abschliessen(new SchaetzanforderungId(id), user.getBenutzerId());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/api/schaetzanforderungen/{id}/export")
    public ResponseEntity<byte[]> exportieren(
            @PathVariable UUID id,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        byte[] excelData = exportierenUseCase.alsExcelExportieren(
                new SchaetzanforderungId(id), user.getBenutzerId());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=export.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelData);
    }

    @GetMapping("/api/schaetzanforderungen/{id}/schaetzer-status")
    public ResponseEntity<List<SchaetzerStatusResponse>> schaetzerStatus(
            @PathVariable UUID id,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        var status = schaetzerStatusUseCase.schaetzerStatus(
                new SchaetzanforderungId(id), user.getBenutzerId());
        var response = status.stream()
                .map(s -> new SchaetzerStatusResponse(
                        s.email().wert(),
                        s.status().name(),
                        s.geschaetzteAnforderungen(),
                        s.gesamtAnforderungen()))
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/schaetzanforderungen/{id}/konsolidierung")
    public ResponseEntity<KonsolidierungResponse> konsolidierung(
            @PathVariable UUID id,
            @AuthenticationPrincipal SchaetztoolUserDetails user) {
        var ergebnis = konsolidierungUseCase.konsolidierung(
                new SchaetzanforderungId(id), user.getBenutzerId());
        var anforderungen = ergebnis.anforderungen().entrySet().stream()
                .collect(java.util.stream.Collectors.toMap(
                        e -> e.getKey().wert(),
                        e -> {
                            var ak = e.getValue();
                            var schaetzerWerte = ak.schaetzerWerte().stream()
                                    .map(sw -> new KonsolidierungResponse.SchaetzerWertResponse(
                                            sw.email().wert(),
                                            sw.wert().wert(),
                                            sw.kommentar()))
                                    .toList();
                            return new KonsolidierungResponse.AnforderungKonsolidierungResponse(
                                    ak.bezeichnung(),
                                    schaetzerWerte,
                                    ak.minimum().wert(),
                                    ak.maximum().wert(),
                                    ak.mittelwert().wert());
                        }));
        return ResponseEntity.ok(new KonsolidierungResponse(anforderungen));
    }
}
