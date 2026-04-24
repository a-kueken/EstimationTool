# Implementation Plan

- [x] 1. Write bug condition exploration test
  - **Property 1: Bug Condition** — Invite-Flow Schreiboperationen scheitern ohne Session
  - **CRITICAL**: This test MUST FAIL on unfixed code — failure confirms the bug exists
  - **DO NOT attempt to fix the test or the code when it fails**
  - **NOTE**: This test encodes the expected behavior — it will validate the fix when it passes after implementation
  - **GOAL**: Surface counterexamples that demonstrate the bug exists
  - **Scoped PBT Approach**: Scope the property to the concrete failing cases: after `GET /api/invite/{token}` with a valid token, subsequent write operations (`PUT .../schaetzwerte`, `POST .../abschliessen`, `POST .../wiedereroeffnen`) on the same session should return HTTP 200
  - Create test class `InviteFlowSessionBugConditionPropertyTest.java` in `src/test/java/de/twinbait/schaetztool/identitaet/infrastructure/security/`
  - Use `@JqwikSpringSupport`, `@SpringBootTest`, `@ActiveProfiles("test")` (matching existing PBT pattern)
  - Use Allure annotations: `@Epic("Security")`, `@Feature("Invite-Flow Session")`, `@Severity(SeverityLevel.CRITICAL)`
  - Write a jqwik `@Property` test that:
    1. Creates a Projekt, Schaetzanforderung with Anforderungsgruppe/Anforderung, and a Schaetzdurchfuehrung with a valid InviteLink
    2. Uses `MockMvc` (or `TestRestTemplate`) to call `GET /api/invite/{token}` — expect 200
    3. With the same session, calls `PUT /api/schaetzdurchfuehrungen/{id}/schaetzwerte` — asserts HTTP 200 (expected behavior from design)
    4. With the same session, calls `POST /api/schaetzdurchfuehrungen/{id}/abschliessen` — asserts HTTP 200
    5. With the same session, calls `POST /api/schaetzdurchfuehrungen/{id}/wiedereroeffnen` — asserts HTTP 200
  - Use `@ForAll` to generate varying valid invite tokens (or use fixed test data with `@Property(tries = 1)` for deterministic bug)
  - Run test on UNFIXED code
  - **EXPECTED OUTCOME**: Test FAILS — write operations return 401 instead of 200 (this confirms the bug exists per `isBugCondition` from design)
  - Document counterexamples: "After `GET /api/invite/{token}` returns 200, `PUT .../schaetzwerte` returns 401 instead of 200 — no session/authentication established by invite endpoint"
  - Mark task complete when test is written, run, and failure is documented
  - _Requirements: 1.1, 1.2, 1.3, 2.1, 2.2, 2.3_

- [x] 2. Write preservation property tests (BEFORE implementing fix)
  - **Property 2: Preservation** — Bestehende Sicherheitsregeln unverändert
  - **IMPORTANT**: Follow observation-first methodology
  - Create test class `InviteFlowPreservationPropertyTest.java` in `src/test/java/de/twinbait/schaetztool/identitaet/infrastructure/security/`
  - Use `@JqwikSpringSupport`, `@SpringBootTest`, `@ActiveProfiles("test")` (matching existing PBT pattern)
  - Use Allure annotations: `@Epic("Security")`, `@Feature("Invite-Flow Preservation")`, `@Severity(SeverityLevel.CRITICAL)`
  - **Observe on UNFIXED code, then write properties:**
  - Property 2a — Projektmanager-Session Preservation: For all authenticated Projektmanager users with valid sessions, `PUT/POST /api/schaetzdurchfuehrungen/**` returns 200 (not 401). Use `@ForAll` to generate random Schaetzdurchfuehrung IDs and verify authenticated access works.
  - Property 2b — Unautorisierter Zugriff Preservation: For all requests to `/api/schaetzdurchfuehrungen/**` without session AND without invite token, the system returns HTTP 401. Use `@ForAll` to generate random endpoints (`schaetzwerte`, `abschliessen`, `wiedereroeffnen`) and verify 401.
  - Property 2c — Rollenbasierte Zugriffskontrolle Preservation: For all requests to `/api/projekte/**` and `/api/schaetzanforderungen/**` without PROJEKTMANAGER role, the system returns 401/403. Verify role-based access is unchanged.
  - Property 2d — Invite-Token-Validierung Preservation: For all invalid/expired tokens, `GET /api/invite/{token}` returns 400 or 410 respectively. Verify token validation is unchanged.
  - Property 2e — Auth-Interceptor Preservation (Frontend): Verify that the auth interceptor still redirects to `/login` on 401 for non-invite-context requests (unit test with Angular TestBed if applicable, otherwise document as manual verification)
  - Verify all preservation tests PASS on UNFIXED code
  - **EXPECTED OUTCOME**: Tests PASS (this confirms baseline behavior to preserve)
  - Mark task complete when tests are written, run, and passing on unfixed code
  - _Requirements: 3.1, 3.2, 3.3, 3.4, 3.5, 3.6_

- [x] 3. Fix for Invite-Link Session Loss

  - [x] 3.1 Create `InviteTokenAuthentication` class
    - Create `src/main/java/de/twinbait/schaetztool/identitaet/infrastructure/security/InviteTokenAuthentication.java`
    - Extend `AbstractAuthenticationToken`
    - Store `SchaetzdurchfuehrungId` and `EmailAdresse` (Schätzer-E-Mail) from the validated invite token
    - Grant authority `ROLE_INVITE_SCHAETZER`
    - Set `authenticated = true` after successful token validation
    - This is an infrastructure/security class — framework dependencies (Spring Security) are allowed here per hexagonal architecture rules
    - _Bug_Condition: isBugCondition(request) where request.session IS NULL AND request.url MATCHES "/api/schaetzdurchfuehrungen/{id}/\*\*" AND request.originatedFromInviteFlow == true_
    - _Expected_Behavior: After invite token validation, an Authentication object exists in SecurityContext, so `.authenticated()` check passes_
    - _Preservation: Existing `SchaetztoolUserDetails`-based authentication for Projektmanager remains unchanged_
    - _Requirements: 2.1, 2.2, 2.3_

  - [x] 3.2 Create `InviteTokenAuthenticationFilter`
    - Create `src/main/java/de/twinbait/schaetztool/identitaet/infrastructure/security/InviteTokenAuthenticationFilter.java`
    - Extend `OncePerRequestFilter`
    - Only activate on `GET /api/invite/{token}` requests (check URL pattern)
    - Extract token from URL path
    - Validate token via `SchaetzdurchfuehrungAbfragenUseCase.fuerInviteToken()`
    - On success: create `InviteTokenAuthentication`, set in `SecurityContextHolder`, and ensure session is created (`request.getSession(true)`)
    - On failure (invalid/expired token): let the request proceed without authentication (existing error handling in controller will return 400/410)
    - Register as a Spring `@Component` or create via `@Bean` in SecurityConfig
    - _Bug_Condition: isBugCondition(request) — the filter addresses the root cause by establishing a session with Authentication on invite access_
    - _Expected_Behavior: After filter execution on valid invite token, SecurityContext contains InviteTokenAuthentication and session is established_
    - _Preservation: Filter only activates on GET /api/invite/{token} — all other requests pass through unchanged_
    - _Requirements: 2.1, 2.2, 2.3, 3.1, 3.2, 3.3, 3.4_

  - [x] 3.3 Register filter in `SecurityConfig`
    - Modify `src/main/java/de/twinbait/schaetztool/identitaet/infrastructure/security/SecurityConfig.java`
    - Inject `InviteTokenAuthenticationFilter` into `SecurityConfig`
    - Add filter to the security chain using `.addFilterAfter(inviteTokenAuthenticationFilter, SecurityContextHolderFilter.class)` (or appropriate position — after session management, before authorization)
    - The existing `.requestMatchers("/api/schaetzdurchfuehrungen/**").authenticated()` rule will automatically accept the `InviteTokenAuthentication` — no rule change needed
    - Ensure `permitAll()` for `/api/invite/**` remains so the filter can process the request
    - Do NOT modify ArchUnit tests
    - _Bug_Condition: The filter bridges the gap between permitAll() invite endpoint and authenticated() write endpoints_
    - _Expected_Behavior: Security chain now includes invite token authentication, making write operations accessible after invite access_
    - _Preservation: All existing security rules remain unchanged — only a new filter is added_
    - _Requirements: 2.1, 2.2, 2.3, 3.1, 3.2, 3.5_

  - [x] 3.4 Update frontend auth interceptor for invite context
    - Modify `frontend/src/app/core/interceptors/auth.interceptor.ts`
    - When a 401 is received and the current Angular route is `/invite/:token` (invite context), do NOT redirect to `/login`
    - Instead, let the error propagate so the `InviteComponent` can display an appropriate error message
    - Use `inject(Router)` to check `router.url` for `/invite/` prefix
    - For all non-invite contexts, continue redirecting to `/login` as before
    - _Bug_Condition: Frontend interceptor amplifies the bug by redirecting invite users to login on 401_
    - _Expected_Behavior: Invite-context 401s show error in UI instead of redirect; non-invite 401s still redirect to /login_
    - _Preservation: Non-invite 401 handling remains identical (Requirement 3.6)_
    - _Requirements: 2.1, 2.2, 2.3, 3.6_

  - [x] 3.5 Verify bug condition exploration test now passes
    - **Property 1: Expected Behavior** — Invite-Flow Schreiboperationen erfolgreich
    - **IMPORTANT**: Re-run the SAME test from task 1 — do NOT write a new test
    - The test from task 1 encodes the expected behavior (HTTP 200 for write operations after invite access)
    - When this test passes, it confirms the expected behavior is satisfied
    - Run `InviteFlowSessionBugConditionPropertyTest` from step 1
    - **EXPECTED OUTCOME**: Test PASSES (confirms bug is fixed — write operations return 200 after invite session establishment)
    - _Requirements: 2.1, 2.2, 2.3_

  - [x] 3.6 Verify preservation tests still pass
    - **Property 2: Preservation** — Bestehende Sicherheitsregeln unverändert
    - **IMPORTANT**: Re-run the SAME tests from task 2 — do NOT write new tests
    - Run `InviteFlowPreservationPropertyTest` from step 2
    - **EXPECTED OUTCOME**: Tests PASS (confirms no regressions)
    - Confirm all preservation properties still hold after fix:
      - Projektmanager sessions work as before
      - Unauthenticated access without token still returns 401
      - Role-based access control unchanged
      - Invalid/expired token handling unchanged
      - Auth interceptor still redirects non-invite 401s to /login

- [x] 4. Checkpoint — Ensure all tests pass
  - Run full test suite: `mvn test -Dtest="InviteFlowSessionBugConditionPropertyTest,InviteFlowPreservationPropertyTest,SchaetzdurchfuehrungControllerTest,SchaetzerIsolationPropertyTest,DatenisolationProjektmanagerPropertyTest" -pl .`
  - Verify all ArchUnit tests still pass (MUST NOT be modified)
  - Verify all existing `SchaetzdurchfuehrungControllerTest` tests still pass (especially the `ohneAuthentifizierung` tests that assert 401)
  - Verify Allure results are generated in `allure-results/` directory
  - Ask the user if questions arise
