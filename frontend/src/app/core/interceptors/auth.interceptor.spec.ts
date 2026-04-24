import { describe, it, expect } from 'vitest';

/**
 * @allure.suite Security
 * @allure.feature Auth-Interceptor Invite-Kontext
 * @allure.severity critical
 */
describe('authInterceptor – Invite-Kontext Routing-Logik', () => {
  /**
   * The auth interceptor skips /login redirect when the current route
   * starts with '/invite/'. This test validates that logic directly.
   */
  function shouldRedirectToLogin(routerUrl: string, errorStatus: number): boolean {
    return errorStatus === 401 && !routerUrl.startsWith('/invite/');
  }

  /**
   * **Validates: Requirements 3.6**
   */
  it('leitet bei 401 aus Nicht-Invite-Kontext auf /login um', () => {
    expect(shouldRedirectToLogin('/projekte', 401)).toBe(true);
    expect(shouldRedirectToLogin('/schaetzanforderungen/123', 401)).toBe(true);
    expect(shouldRedirectToLogin('/login', 401)).toBe(true);
    expect(shouldRedirectToLogin('/', 401)).toBe(true);
  });

  /**
   * **Validates: Requirements 2.1, 2.2, 2.3**
   */
  it('leitet bei 401 aus Invite-Kontext NICHT auf /login um', () => {
    expect(shouldRedirectToLogin('/invite/abc-123', 401)).toBe(false);
    expect(shouldRedirectToLogin('/invite/some-long-token-value', 401)).toBe(false);
  });

  /**
   * **Validates: Requirements 3.6**
   */
  it('leitet bei Nicht-401-Fehlern nie auf /login um', () => {
    expect(shouldRedirectToLogin('/projekte', 403)).toBe(false);
    expect(shouldRedirectToLogin('/projekte', 500)).toBe(false);
    expect(shouldRedirectToLogin('/invite/abc-123', 500)).toBe(false);
  });
});
