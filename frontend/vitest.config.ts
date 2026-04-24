/// <reference types="vitest" />
import { defineConfig } from 'vitest/config';

export default defineConfig({
  test: {
    globals: true,
    environment: 'jsdom',
    setupFiles: ['@analogjs/vitest-angular/setup-zone'],
    include: ['src/**/*.spec.ts'],
    reporters: ['default', 'allure-vitest/reporter'],
    outputFile: {
      'allure-vitest/reporter': 'allure-results/results.json',
    },
  },
});
