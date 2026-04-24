import { Component, input } from '@angular/core';

@Component({
  selector: 'app-empty-state',
  standalone: true,
  template: `
    <div class="empty-state">
      <span class="empty-state__icon">{{ icon() }}</span>
      <h3 class="empty-state__title">{{ title() }}</h3>
      @if (subtitle()) {
        <p class="empty-state__subtitle">{{ subtitle() }}</p>
      }
      <div class="empty-state__action">
        <ng-content />
      </div>
    </div>
  `,
  styles: `
    .empty-state {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 3rem 1.5rem;
      text-align: center;
    }

    .empty-state__icon {
      font-size: 3rem;
      margin-bottom: 1rem;
      opacity: 0.6;
    }

    .empty-state__title {
      color: var(--color-text-primary);
      font-size: 1.125rem;
      font-weight: 600;
      margin-bottom: 0.5rem;
    }

    .empty-state__subtitle {
      color: var(--color-text-tertiary);
      font-size: 0.875rem;
      max-width: 320px;
      line-height: 1.5;
      margin-bottom: 1rem;
    }

    .empty-state__action {
      margin-top: 0.5rem;
    }
  `,
})
export class EmptyStateComponent {
  readonly icon = input('○');
  readonly title = input.required<string>();
  readonly subtitle = input<string | undefined>(undefined);
}
