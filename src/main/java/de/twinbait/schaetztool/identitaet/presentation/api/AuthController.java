package de.twinbait.schaetztool.identitaet.presentation.api;

import de.twinbait.schaetztool.identitaet.application.port.in.AnmeldenCommand;
import de.twinbait.schaetztool.identitaet.application.port.in.AnmeldenErgebnis;
import de.twinbait.schaetztool.identitaet.application.port.in.AnmeldenUseCase;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AnmeldenUseCase anmeldenUseCase;
    private final AuthenticationManager authenticationManager;

    public AuthController(AnmeldenUseCase anmeldenUseCase,
                          AuthenticationManager authenticationManager) {
        this.anmeldenUseCase = anmeldenUseCase;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/anmelden")
    public ResponseEntity<AnmeldenResponse> anmelden(
            @RequestBody AnmeldenRequest request,
            HttpServletRequest httpRequest) {
        var ergebnis = anmeldenUseCase.anmelden(
                new AnmeldenCommand(request.email(), request.passwort()));

        var authToken = new UsernamePasswordAuthenticationToken(
                request.email(), request.passwort());
        var authentication = authenticationManager.authenticate(authToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        HttpSession session = httpRequest.getSession(true);
        session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());

        return ResponseEntity.ok(new AnmeldenResponse(
                ergebnis.benutzerId().wert(),
                ergebnis.email().wert(),
                ergebnis.rolle().name()));
    }
}
