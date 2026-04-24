import '@angular/compiler';
import { describe, it, expect } from 'vitest';
import { routes } from './app.routes';

/**
 * @allure.suite Routing
 * @allure.feature ui-redesign
 * @allure.severity critical
 */
describe('App Routes', () => {
  /**
   * **Validates: Requirements 9.1**
   *
   * Die Route für die Schätzer-Ansicht ist registriert.
   */
  it('enthält die Route schaetzanforderungen/:id/schaetzer-ansicht', () => {
    const route = routes.find(r => r.path === 'schaetzanforderungen/:id/schaetzer-ansicht');
    expect(route).toBeDefined();
  });

  /**
   * **Validates: Requirements 9.1**
   *
   * Die Route für die Konsolidierung ist registriert.
   */
  it('enthält die Route schaetzanforderungen/:id/konsolidierung', () => {
    const route = routes.find(r => r.path === 'schaetzanforderungen/:id/konsolidierung');
    expect(route).toBeDefined();
  });

  /**
   * **Validates: Requirements 9.1**
   *
   * Beide neuen Routen haben canActivate mit authGuard konfiguriert.
   */
  it('schützt beide neuen Routen mit authGuard', () => {
    const schaetzerRoute = routes.find(r => r.path === 'schaetzanforderungen/:id/schaetzer-ansicht');
    const konsolidierungRoute = routes.find(r => r.path === 'schaetzanforderungen/:id/konsolidierung');

    expect(schaetzerRoute?.canActivate).toBeDefined();
    expect(schaetzerRoute!.canActivate!.length).toBeGreaterThan(0);

    expect(konsolidierungRoute?.canActivate).toBeDefined();
    expect(konsolidierungRoute!.canActivate!.length).toBeGreaterThan(0);

    // Both should use the same guard as the existing protected routes
    const projekteRoute = routes.find(r => r.path === 'projekte');
    expect(schaetzerRoute!.canActivate).toEqual(projekteRoute!.canActivate);
    expect(konsolidierungRoute!.canActivate).toEqual(projekteRoute!.canActivate);
  });

  /**
   * **Validates: Requirements 9.1**
   *
   * Die Schätzer-Ansicht-Route hat eine loadComponent-Funktion konfiguriert.
   */
  it('hat loadComponent für die Schätzer-Ansicht-Route konfiguriert', async () => {
    const route = routes.find(r => r.path === 'schaetzanforderungen/:id/schaetzer-ansicht');
    expect(route?.loadComponent).toBeDefined();
    expect(typeof route!.loadComponent).toBe('function');
    // Verify the lazy-loaded component resolves successfully
    const component = await (route!.loadComponent as Function)();
    expect(component).toBeDefined();
  });

  /**
   * **Validates: Requirements 9.1**
   *
   * Die Konsolidierung-Route hat eine loadComponent-Funktion konfiguriert.
   */
  it('hat loadComponent für die Konsolidierung-Route konfiguriert', async () => {
    const route = routes.find(r => r.path === 'schaetzanforderungen/:id/konsolidierung');
    expect(route?.loadComponent).toBeDefined();
    expect(typeof route!.loadComponent).toBe('function');
    // Verify the lazy-loaded component resolves successfully
    const component = await (route!.loadComponent as Function)();
    expect(component).toBeDefined();
  });

  /**
   * **Validates: Requirements 9.1**
   *
   * Die neuen Routen stehen VOR der generischen schaetzanforderungen/:id Route,
   * damit Angular die spezifischeren Pfade zuerst matcht.
   */
  it('platziert die neuen Routen vor der generischen :id Route', () => {
    const schaetzerIdx = routes.findIndex(r => r.path === 'schaetzanforderungen/:id/schaetzer-ansicht');
    const konsolidierungIdx = routes.findIndex(r => r.path === 'schaetzanforderungen/:id/konsolidierung');
    const detailIdx = routes.findIndex(r => r.path === 'schaetzanforderungen/:id');

    expect(schaetzerIdx).toBeGreaterThan(-1);
    expect(konsolidierungIdx).toBeGreaterThan(-1);
    expect(detailIdx).toBeGreaterThan(-1);
    expect(schaetzerIdx).toBeLessThan(detailIdx);
    expect(konsolidierungIdx).toBeLessThan(detailIdx);
  });
});
