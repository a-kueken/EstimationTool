import { describe, it, expect } from 'vitest';
import * as fs from 'node:fs';
import * as path from 'node:path';
import fc from 'fast-check';

/**
 * @allure.suite Design System
 * @allure.feature ui-redesign
 * @allure.severity critical
 */
describe('Design System Smoke Tests', () => {
  const stylesPath = path.resolve(__dirname, '../../src/styles.scss');
  const stylesContent = fs.readFileSync(stylesPath, 'utf-8');

  describe('CSS Custom Properties – Farb-Tokens (Requirement 1.1)', () => {
    const colorTokens: Record<string, string> = {
      '--color-bg-primary': '#12161C',
      '--color-bg-secondary': '#192332',
      '--color-text-primary': '#FFFFFF',
      '--color-text-secondary': '#B0BEC5',
      '--color-text-tertiary': '#78909C',
      '--color-orange': '#FF682D',
      '--color-amber': '#FFA000',
      '--color-teal': '#1CB4C6',
      '--color-lime': '#B2D34A',
      '--color-purple': '#513D69',
      '--color-red': '#FF232F',
    };

    for (const [token, value] of Object.entries(colorTokens)) {
      it(`defines ${token} with value ${value}`, () => {
        const regex = new RegExp(`${token.replace(/[-/]/g, '\\$&')}:\\s*${value.replace(/[()]/g, '\\$&')}`, 'i');
        expect(stylesContent).toMatch(regex);
      });
    }

    it('defines --color-border as rgba(255, 255, 255, 0.08)', () => {
      const regex = /--color-border:\s*rgba\(\s*255\s*,\s*255\s*,\s*255\s*,\s*0\.08\s*\)/;
      expect(stylesContent).toMatch(regex);
    });

    it('defines --color-border-hover as rgba(255, 255, 255, 0.14)', () => {
      const regex = /--color-border-hover:\s*rgba\(\s*255\s*,\s*255\s*,\s*255\s*,\s*0\.14\s*\)/;
      expect(stylesContent).toMatch(regex);
    });
  });

  describe('Font-Konfiguration (Requirement 1.2)', () => {
    it('imports DM Sans font', () => {
      expect(stylesContent).toMatch(/DM\+Sans|DM Sans/);
    });

    it('imports DM Mono font', () => {
      expect(stylesContent).toMatch(/DM\+Mono|DM Mono/);
    });

    it('sets DM Sans as primary font-family on body', () => {
      expect(stylesContent).toMatch(/font-family:\s*['"]DM Sans['"]/);
    });

    it('provides a .font-mono utility class for DM Mono', () => {
      expect(stylesContent).toMatch(/\.font-mono/);
      expect(stylesContent).toMatch(/font-family:\s*['"]DM Mono['"]/);
    });
  });

  describe('Border-Radius-Tokens (Requirement 1.3)', () => {
    const radiusTokens: Record<string, string> = {
      '--radius-input': '8px',
      '--radius-card': '10px',
      '--radius-modal': '12px',
      '--radius-login-card': '14px',
      '--radius-badge': '20px',
    };

    for (const [token, value] of Object.entries(radiusTokens)) {
      it(`defines ${token} with value ${value}`, () => {
        const regex = new RegExp(`${token.replace(/[-]/g, '\\$&')}:\\s*${value.replace(/[-]/g, '\\$&')}`);
        expect(stylesContent).toMatch(regex);
      });
    }
  });
});


// --- WCAG Contrast Ratio Helpers ---

function hexToRgb(hex: string): [number, number, number] {
  const h = hex.replace('#', '');
  return [
    parseInt(h.substring(0, 2), 16),
    parseInt(h.substring(2, 4), 16),
    parseInt(h.substring(4, 6), 16),
  ];
}

function srgbToLinear(c: number): number {
  const s = c / 255;
  return s <= 0.04045 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
}

function relativeLuminance(hex: string): number {
  const [r, g, b] = hexToRgb(hex);
  return 0.2126 * srgbToLinear(r) + 0.7152 * srgbToLinear(g) + 0.0722 * srgbToLinear(b);
}

function contrastRatio(fg: string, bg: string): number {
  const l1 = relativeLuminance(fg);
  const l2 = relativeLuminance(bg);
  const lighter = Math.max(l1, l2);
  const darker = Math.min(l1, l2);
  return (lighter + 0.05) / (darker + 0.05);
}

// --- Color pair definitions from the Design System ---

interface ColorPair {
  fg: string;
  bg: string;
  fgName: string;
  bgName: string;
  usage: 'normal' | 'large';
}

const designSystemColorPairs: ColorPair[] = [
  // --color-text-primary on backgrounds (normal text)
  { fg: '#FFFFFF', bg: '#12161C', fgName: '--color-text-primary', bgName: '--color-bg-primary', usage: 'normal' },
  { fg: '#FFFFFF', bg: '#192332', fgName: '--color-text-primary', bgName: '--color-bg-secondary', usage: 'normal' },
  // --color-text-secondary on backgrounds (normal text)
  { fg: '#B0BEC5', bg: '#12161C', fgName: '--color-text-secondary', bgName: '--color-bg-primary', usage: 'normal' },
  { fg: '#B0BEC5', bg: '#192332', fgName: '--color-text-secondary', bgName: '--color-bg-secondary', usage: 'normal' },
  // --color-text-tertiary on backgrounds (large text – used for labels, hints)
  { fg: '#78909C', bg: '#12161C', fgName: '--color-text-tertiary', bgName: '--color-bg-primary', usage: 'large' },
  { fg: '#78909C', bg: '#192332', fgName: '--color-text-tertiary', bgName: '--color-bg-secondary', usage: 'large' },
  // --color-teal on backgrounds (large text – used for headings, links, badges)
  { fg: '#1CB4C6', bg: '#12161C', fgName: '--color-teal', bgName: '--color-bg-primary', usage: 'large' },
  { fg: '#1CB4C6', bg: '#192332', fgName: '--color-teal', bgName: '--color-bg-secondary', usage: 'large' },
  // --color-orange on bg-primary (large text – used for headings, badges)
  { fg: '#FF682D', bg: '#12161C', fgName: '--color-orange', bgName: '--color-bg-primary', usage: 'large' },
  // --color-lime on bg-primary (large text – used for badges, buttons)
  { fg: '#B2D34A', bg: '#12161C', fgName: '--color-lime', bgName: '--color-bg-primary', usage: 'large' },
  // --color-amber on bg-primary (large text – used for badges, buttons)
  { fg: '#FFA000', bg: '#12161C', fgName: '--color-amber', bgName: '--color-bg-primary', usage: 'large' },
];

/**
 * @allure.suite Design System
 * @allure.feature ui-redesign
 * @allure.severity critical
 */
describe('Property 13: Farbkontrast-Compliance', () => {
  /**
   * **Validates: Requirements 11.4**
   *
   * Für jedes im Design-System definierte Paar aus (Textfarbe, Hintergrundfarbe)
   * soll das berechnete Kontrastverhältnis ≥ 4.5:1 für normalen Text und
   * ≥ 3:1 für großen Text betragen.
   */
  it('alle Design-System-Farbpaare erfüllen WCAG-Kontrastverhältnisse', () => {
    const pairArb = fc.constantFrom(...designSystemColorPairs);

    fc.assert(
      fc.property(pairArb, (pair) => {
        const ratio = contrastRatio(pair.fg, pair.bg);
        const minRatio = pair.usage === 'normal' ? 4.5 : 3.0;

        if (ratio < minRatio) {
          return false;
        }
        return true;
      }),
      { numRuns: 100 },
    );
  });
});
