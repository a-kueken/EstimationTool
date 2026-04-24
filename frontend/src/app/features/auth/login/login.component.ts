import { Component, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule],
  template: `
    <div class="login-page">
      <div class="login-card">
        <!-- Logo + Branding -->
        <div class="login-branding">
          <div class="login-logo" aria-hidden="true">S</div>
          <h1 class="login-title">Schätztool</h1>
          <p class="login-subtitle">IT-Projekt-Aufwandsschätzungen</p>
        </div>

        <!-- Form -->
        <form [formGroup]="loginForm" (ngSubmit)="onSubmit()" aria-label="Anmeldeformular">
          @if (fehlerMeldung()) {
            <div class="login-error" role="alert" aria-live="polite">
              {{ fehlerMeldung() }}
            </div>
          }

          <div class="login-field">
            <label class="login-field__label" for="email">
              E-MAIL-ADRESSE <span class="login-field__required" aria-hidden="true">*</span>
            </label>
            <input
              id="email"
              type="email"
              formControlName="email"
              placeholder="name@beispiel.de"
              autocomplete="email"
              class="login-input"
              [class.login-input--invalid]="loginForm.controls.email.invalid && loginForm.controls.email.touched"
              [attr.aria-invalid]="loginForm.controls.email.invalid && loginForm.controls.email.touched"
              aria-describedby="email-error"
            />
            @if (loginForm.controls.email.invalid && loginForm.controls.email.touched) {
              <span id="email-error" class="login-field__error" role="alert">
                Bitte geben Sie eine gültige E-Mail-Adresse ein.
              </span>
            }
          </div>

          <div class="login-field">
            <label class="login-field__label" for="passwort">
              PASSWORT <span class="login-field__required" aria-hidden="true">*</span>
            </label>
            <input
              id="passwort"
              type="password"
              formControlName="passwort"
              placeholder="Passwort"
              autocomplete="current-password"
              class="login-input"
              [class.login-input--invalid]="loginForm.controls.passwort.invalid && loginForm.controls.passwort.touched"
              [attr.aria-invalid]="loginForm.controls.passwort.invalid && loginForm.controls.passwort.touched"
              aria-describedby="passwort-error"
            />
            @if (loginForm.controls.passwort.invalid && loginForm.controls.passwort.touched) {
              <span id="passwort-error" class="login-field__error" role="alert">
                Bitte geben Sie Ihr Passwort ein.
              </span>
            }
            <a class="login-forgot" href="javascript:void(0)">Passwort vergessen?</a>
          </div>

          <button
            type="submit"
            class="login-btn"
            [disabled]="laedt()"
            [attr.aria-busy]="laedt()"
          >
            {{ laedt() ? 'Anmelden …' : 'Anmelden' }}
          </button>
        </form>

        <!-- Divider + Invite hint -->
        <div class="login-divider">
          <span class="login-divider__line"></span>
        </div>
        <p class="login-invite-hint">
          Schätzer? Direkt per <a class="login-invite-link" href="/invite">Invite-Link →</a>
        </p>
      </div>

      <!-- Footer -->
      <footer class="login-footer">© 2026 Schätztool · MVP v1.0</footer>
    </div>
  `,
  styles: `
    .login-page {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      min-height: 100vh;
      background-color: var(--color-bg-primary);
      padding: 1rem;
    }

    .login-card {
      width: 100%;
      max-width: 420px;
      background-color: var(--color-bg-secondary);
      border-radius: var(--radius-login-card, 14px);
      padding: 2.5rem;
    }

    /* Branding */
    .login-branding {
      display: flex;
      flex-direction: column;
      align-items: center;
      margin-bottom: 2rem;
    }

    .login-logo {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 48px;
      height: 48px;
      background: var(--color-orange);
      color: #fff;
      font-weight: 700;
      font-size: 1.5rem;
      border-radius: 10px;
      margin-bottom: 1rem;
    }

    .login-title {
      color: var(--color-text-primary);
      font-size: 1.75rem;
      font-weight: 700;
      margin-bottom: 0.25rem;
    }

    .login-subtitle {
      color: var(--color-text-secondary);
      font-size: 0.9rem;
    }

    /* Error */
    .login-error {
      background-color: rgba(255, 35, 47, 0.12);
      color: var(--color-red);
      padding: 0.75rem 1rem;
      border-radius: var(--radius-input, 8px);
      font-size: 0.85rem;
      margin-bottom: 1.25rem;
      border: 1px solid rgba(255, 35, 47, 0.25);
    }

    /* Fields */
    .login-field {
      margin-bottom: 1.25rem;
    }

    .login-field__label {
      display: block;
      font-size: 0.75rem;
      font-weight: 600;
      letter-spacing: 0.05em;
      color: var(--color-text-secondary);
      margin-bottom: 6px;
    }

    .login-field__required {
      color: var(--color-red, #FF232F);
      margin-left: 2px;
    }

    .login-field__error {
      display: block;
      color: var(--color-red);
      font-size: 0.8rem;
      margin-top: 0.3rem;
    }

    .login-input {
      width: 100%;
      padding: 10px 14px;
      background: var(--color-bg-primary);
      border: 1px solid var(--color-border);
      border-radius: var(--radius-input, 8px);
      color: var(--color-text-primary);
      font-family: inherit;
      font-size: 0.9375rem;
      line-height: 1.4;
      outline: none;
      transition: border-color 0.15s ease;
    }

    .login-input::placeholder {
      color: var(--color-text-tertiary);
    }

    .login-input:focus {
      border-color: var(--color-orange);
    }

    .login-input--invalid {
      border-color: var(--color-red);
    }

    /* Forgot password */
    .login-forgot {
      display: inline-block;
      margin-top: 6px;
      font-size: 0.8125rem;
      color: var(--color-teal);
      text-decoration: none;
      cursor: pointer;
    }

    .login-forgot:hover {
      text-decoration: underline;
    }

    /* Submit button */
    .login-btn {
      width: 100%;
      padding: 10px 20px;
      margin-top: 0.5rem;
      background-color: var(--color-orange);
      color: #fff;
      font-family: inherit;
      font-size: 0.9375rem;
      font-weight: 500;
      border: none;
      border-radius: var(--radius-input, 8px);
      cursor: pointer;
      transition: opacity 0.15s ease;
      line-height: 1;
    }

    .login-btn:hover:not(:disabled) {
      opacity: 0.9;
    }

    .login-btn:disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }

    /* Divider */
    .login-divider {
      display: flex;
      align-items: center;
      margin: 1.5rem 0 1rem;
    }

    .login-divider__line {
      flex: 1;
      height: 1px;
      background: var(--color-border);
    }

    /* Invite hint */
    .login-invite-hint {
      text-align: center;
      font-size: 0.8125rem;
      color: var(--color-text-tertiary);
    }

    .login-invite-link {
      color: var(--color-teal);
      text-decoration: none;
    }

    .login-invite-link:hover {
      text-decoration: underline;
    }

    /* Footer */
    .login-footer {
      margin-top: 2rem;
      font-size: 0.75rem;
      color: var(--color-text-tertiary);
    }
  `,
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly fehlerMeldung = signal<string | null>(null);
  readonly laedt = signal(false);

  readonly loginForm = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    passwort: ['', [Validators.required]],
  });

  onSubmit(): void {
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    this.fehlerMeldung.set(null);
    this.laedt.set(true);

    const { email, passwort } = this.loginForm.getRawValue();

    this.authService.anmelden(email, passwort).subscribe({
      next: () => {
        this.router.navigate(['/projekte']);
      },
      error: (err) => {
        this.laedt.set(false);
        if (err.status === 401) {
          this.fehlerMeldung.set('E-Mail oder Passwort ist ungültig.');
        } else {
          this.fehlerMeldung.set('Anmeldung fehlgeschlagen. Bitte versuchen Sie es erneut.');
        }
      },
    });
  }
}
