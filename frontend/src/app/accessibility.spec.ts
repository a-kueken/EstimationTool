import { describe, it, expect } from 'vitest';
import * as fs from 'node:fs';
import * as path from 'node:path';

const componentsDir = path.resolve(__dirname, 'shared/components');
const stylesPath = path.resolve(__dirname, '../styles.scss');

/**
 * @allure.suite Accessibility
 * @allure.feature ui-redesign
 * @allure.severity critical
 */
describe('Barrierefreiheit – ARIA-Attribute in Komponenten-Templates', () => {
  /**
   * **Validates: Requirements 11.2**
   */
  describe('ModalComponent', () => {
    const source = fs.readFileSync(path.join(componentsDir, 'modal.component.ts'), 'utf-8');

    it('hat role="dialog"', () => {
      expect(source).toContain('role="dialog"');
    });

    it('hat aria-modal="true"', () => {
      expect(source).toContain('aria-modal="true"');
    });

    it('hat aria-label für den Titel', () => {
      expect(source).toMatch(/\[attr\.aria-label\]/);
    });

    it('hat einen Close-Button mit aria-label', () => {
      expect(source).toMatch(/aria-label="Schließen"/);
    });
  });

  /**
   * **Validates: Requirements 11.2**
   */
  describe('TabsComponent', () => {
    const source = fs.readFileSync(path.join(componentsDir, 'tabs.component.ts'), 'utf-8');

    it('hat role="tablist" auf dem Container', () => {
      expect(source).toContain('role="tablist"');
    });

    it('hat role="tab" auf jedem Tab-Button', () => {
      expect(source).toContain('role="tab"');
    });

    it('hat aria-selected Binding', () => {
      expect(source).toMatch(/\[attr\.aria-selected\]/);
    });
  });

  /**
   * **Validates: Requirements 11.2**
   */
  describe('ProgressBarComponent', () => {
    const source = fs.readFileSync(path.join(componentsDir, 'progress-bar.component.ts'), 'utf-8');

    it('hat role="progressbar"', () => {
      expect(source).toContain('role="progressbar"');
    });

    it('hat aria-valuenow Binding', () => {
      expect(source).toMatch(/\[attr\.aria-valuenow\]/);
    });

    it('hat aria-valuemin="0"', () => {
      expect(source).toContain('aria-valuemin="0"');
    });

    it('hat aria-valuemax="100"', () => {
      expect(source).toContain('aria-valuemax="100"');
    });
  });

  /**
   * **Validates: Requirements 11.2**
   */
  describe('BannerComponent', () => {
    const source = fs.readFileSync(path.join(componentsDir, 'banner.component.ts'), 'utf-8');

    it('hat role="status"', () => {
      expect(source).toContain('role="status"');
    });

    it('hat aria-live="polite"', () => {
      expect(source).toContain('aria-live="polite"');
    });
  });

  /**
   * **Validates: Requirements 11.2, 11.3**
   */
  describe('CardComponent', () => {
    const source = fs.readFileSync(path.join(componentsDir, 'card.component.ts'), 'utf-8');

    it('setzt role="button" wenn klickbar', () => {
      expect(source).toMatch(/\[attr\.role\].*clickable.*button/s);
    });

    it('setzt tabindex="0" wenn klickbar', () => {
      expect(source).toMatch(/\[attr\.tabindex\].*clickable.*0/s);
    });

    it('unterstützt Keyboard-Navigation mit Enter', () => {
      expect(source).toMatch(/keydown\.enter/);
    });
  });

  /**
   * **Validates: Requirements 11.2**
   */
  describe('TopbarComponent', () => {
    const source = fs.readFileSync(path.join(componentsDir, 'topbar.component.ts'), 'utf-8');

    it('hat role="navigation"', () => {
      expect(source).toContain('role="navigation"');
    });

    it('hat aria-label="Hauptnavigation"', () => {
      expect(source).toContain('aria-label="Hauptnavigation"');
    });

    it('hat aria-current="page" auf dem aktuellen Breadcrumb', () => {
      expect(source).toContain('aria-current="page"');
    });

    it('hat aria-label="Zur Startseite" auf dem Logo', () => {
      expect(source).toContain('aria-label="Zur Startseite"');
    });

    it('hat aria-label="Abmelden" auf dem Logout-Button', () => {
      expect(source).toContain('aria-label="Abmelden"');
    });
  });

  /**
   * **Validates: Requirements 11.3**
   */
  describe('ButtonComponent', () => {
    const source = fs.readFileSync(path.join(componentsDir, 'button.component.ts'), 'utf-8');

    it('unterstützt disabled-Attribut', () => {
      expect(source).toMatch(/\[disabled\]/);
    });
  });
});

/**
 * @allure.suite Accessibility
 * @allure.feature ui-redesign
 * @allure.severity critical
 */
describe('Barrierefreiheit – Keyboard-Navigation (tabindex)', () => {
  /**
   * **Validates: Requirements 11.3**
   */
  it('CardComponent setzt tabindex bei klickbaren Cards', () => {
    const source = fs.readFileSync(path.join(componentsDir, 'card.component.ts'), 'utf-8');
    expect(source).toMatch(/tabindex/);
  });

  it('TabsComponent Tabs sind als Buttons fokussierbar', () => {
    const source = fs.readFileSync(path.join(componentsDir, 'tabs.component.ts'), 'utf-8');
    expect(source).toMatch(/<button/);
  });

  it('ModalComponent Close-Button ist fokussierbar', () => {
    const source = fs.readFileSync(path.join(componentsDir, 'modal.component.ts'), 'utf-8');
    expect(source).toMatch(/<button[\s\S]*?class="modal__close"/);
  });

  it('ModalComponent unterstützt Escape-Taste zum Schließen', () => {
    const source = fs.readFileSync(path.join(componentsDir, 'modal.component.ts'), 'utf-8');
    expect(source).toMatch(/keydown\.escape/);
  });
});

/**
 * @allure.suite Accessibility
 * @allure.feature ui-redesign
 * @allure.severity normal
 */
describe('Barrierefreiheit – Focus-Visible Styles im globalen Stylesheet', () => {
  const stylesContent = fs.readFileSync(stylesPath, 'utf-8');

  /**
   * **Validates: Requirements 11.3**
   */
  it('definiert globale :focus-visible Styles', () => {
    expect(stylesContent).toMatch(/:focus-visible/);
  });

  it('verwendet --color-orange als Focus-Outline-Farbe', () => {
    expect(stylesContent).toMatch(/focus-visible[\s\S]*?--color-orange/);
  });

  it('definiert outline-offset für Focus-Styles', () => {
    expect(stylesContent).toMatch(/outline-offset/);
  });

  it('definiert einen Skip-to-Content-Link', () => {
    expect(stylesContent).toMatch(/\.skip-to-content/);
  });
});
