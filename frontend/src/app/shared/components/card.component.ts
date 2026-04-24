import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-card',
  standalone: true,
  template: `
    <div
      class="card"
      [class.card--clickable]="clickable()"
      [attr.tabindex]="clickable() ? 0 : null"
      [attr.role]="clickable() ? 'button' : null"
      (click)="clickable() && cardClick.emit()"
      (keydown.enter)="clickable() && cardClick.emit()"
    >
      <ng-content />
    </div>
  `,
  styles: `
    .card {
      background: var(--color-bg-secondary);
      border: 1px solid var(--color-border);
      border-radius: var(--radius-card, 10px);
      padding: 1.25rem;
      transition: border-color 0.15s ease, transform 0.15s ease;
    }

    .card--clickable {
      cursor: pointer;
    }

    .card--clickable:hover,
    .card--clickable:focus-visible {
      border-color: var(--color-border-hover);
      transform: translateY(-1px);
    }

    .card--clickable:focus-visible {
      outline: 2px solid var(--color-orange);
      outline-offset: 2px;
    }
  `,
})
export class CardComponent {
  readonly clickable = input(false);
  readonly cardClick = output<void>();
}
