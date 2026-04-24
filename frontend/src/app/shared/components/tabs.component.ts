import { Component, input, output } from '@angular/core';

/**
 * Pure function to determine if a tab is the active tab.
 * Exported for property-based testing.
 */
export function isActiveTab(tabId: string, activeTabId: string): boolean {
  return tabId === activeTabId;
}

@Component({
  selector: 'app-tabs',
  standalone: true,
  template: `
    <div class="tabs" role="tablist">
      @for (tab of tabs(); track tab.id) {
        <button
          class="tabs__tab"
          [class.tabs__tab--active]="isActive(tab.id)"
          role="tab"
          [attr.aria-selected]="isActive(tab.id)"
          (click)="tabChange.emit(tab.id)"
        >
          {{ tab.label }}
        </button>
      }
    </div>
  `,
  styles: `
    .tabs {
      display: flex;
      gap: 0;
      border-bottom: 1px solid var(--color-border);
    }

    .tabs__tab {
      background: none;
      border: none;
      border-bottom: 3px solid transparent;
      color: var(--color-text-tertiary);
      font-family: inherit;
      font-size: 0.875rem;
      font-weight: 500;
      padding: 0.75rem 1.25rem;
      cursor: pointer;
      transition: color 0.15s ease, border-color 0.15s ease;
    }

    .tabs__tab:hover {
      color: var(--color-text-secondary);
    }

    .tabs__tab--active {
      color: var(--color-text-primary);
      border-bottom-color: var(--color-orange);
    }
  `,
})
export class TabsComponent {
  readonly tabs = input.required<Array<{ id: string; label: string }>>();
  readonly activeTab = input.required<string>();
  readonly tabChange = output<string>();

  isActive(tabId: string): boolean {
    return isActiveTab(tabId, this.activeTab());
  }
}
