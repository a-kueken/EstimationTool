import { Component, input, output } from '@angular/core';
import { Router } from '@angular/router';

export interface BreadcrumbItem {
  label: string;
  route?: string[];
}

export interface RenderedBreadcrumb {
  label: string;
  clickable: boolean;
}

/**
 * Pure function for breadcrumb rendering logic.
 * Returns same number of items as input, preserving label order.
 * Items with a route are clickable, except the last item which is never clickable.
 */
export function renderBreadcrumbs(
  breadcrumbs: Array<{ label: string; route?: string[] }>,
): RenderedBreadcrumb[] {
  if (breadcrumbs.length === 0) return [];

  const lastIndex = breadcrumbs.length - 1;
  return breadcrumbs.map((item, index) => ({
    label: item.label,
    clickable: index !== lastIndex && item.route !== undefined && item.route !== null,
  }));
}

@Component({
  selector: 'app-topbar',
  standalone: true,
  template: `
    <nav class="topbar" role="navigation" aria-label="Hauptnavigation">
      <div class="topbar__left">
        <button
          class="topbar__logo"
          (click)="navigateHome()"
          aria-label="Zur Startseite"
          type="button"
        >
          S
        </button>

        @if (!minimal()) {
          <div class="topbar__breadcrumbs" aria-label="Breadcrumb">
            @for (item of renderedBreadcrumbs; track item.label; let i = $index; let last = $last) {
              @if (i > 0) {
                <span class="topbar__separator" aria-hidden="true">›</span>
              }
              @if (item.clickable) {
                <button
                  class="topbar__breadcrumb topbar__breadcrumb--link"
                  (click)="navigateTo(breadcrumbs()[i].route!)"
                  type="button"
                >
                  {{ item.label }}
                </button>
              } @else {
                <span class="topbar__breadcrumb topbar__breadcrumb--current" aria-current="page">
                  {{ item.label }}
                </span>
              }
            }
          </div>
        }
      </div>

      @if (userName()) {
        <div class="topbar__user">
          <div class="topbar__avatar" aria-hidden="true">
            {{ userName()!.charAt(0).toUpperCase() }}
          </div>
          <span class="topbar__username">{{ userName() }}</span>
          @if (!minimal()) {
            <button
              class="topbar__logout"
              (click)="logout.emit()"
              type="button"
              aria-label="Abmelden"
            >
              Abmelden
            </button>
          }
        </div>
      }
    </nav>
  `,
  styles: `
    .topbar {
      display: flex;
      align-items: center;
      justify-content: space-between;
      height: 56px;
      padding: 0 1.5rem;
      background: var(--color-bg-secondary);
      border-bottom: 1px solid var(--color-border);
    }

    .topbar__left {
      display: flex;
      align-items: center;
      gap: 1rem;
      min-width: 0;
    }

    .topbar__logo {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 32px;
      height: 32px;
      background: var(--color-orange);
      color: #fff;
      font-weight: 700;
      font-size: 1rem;
      border: none;
      border-radius: 6px;
      cursor: pointer;
      flex-shrink: 0;
    }

    .topbar__logo:hover {
      opacity: 0.9;
    }

    .topbar__breadcrumbs {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      min-width: 0;
    }

    .topbar__separator {
      color: var(--color-text-tertiary);
      font-size: 0.875rem;
      flex-shrink: 0;
    }

    .topbar__breadcrumb {
      font-size: 0.875rem;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }

    .topbar__breadcrumb--link {
      color: var(--color-text-secondary);
      background: none;
      border: none;
      padding: 0;
      cursor: pointer;
      font-family: inherit;
    }

    .topbar__breadcrumb--link:hover {
      color: var(--color-text-primary);
    }

    .topbar__breadcrumb--current {
      color: var(--color-text-primary);
      font-weight: 500;
    }

    .topbar__user {
      display: flex;
      align-items: center;
      gap: 0.75rem;
      flex-shrink: 0;
    }

    .topbar__avatar {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 32px;
      height: 32px;
      border-radius: 50%;
      background: var(--color-purple);
      color: #fff;
      font-size: 0.8125rem;
      font-weight: 600;
    }

    .topbar__username {
      font-size: 0.875rem;
      color: var(--color-text-secondary);
    }

    .topbar__logout {
      font-size: 0.8125rem;
      color: var(--color-text-tertiary);
      background: none;
      border: none;
      padding: 4px 8px;
      cursor: pointer;
      font-family: inherit;
      border-radius: var(--radius-input, 8px);
    }

    .topbar__logout:hover {
      color: var(--color-text-primary);
      background: rgba(255, 255, 255, 0.05);
    }
  `,
})
export class TopbarComponent {
  readonly breadcrumbs = input<BreadcrumbItem[]>([]);
  readonly userName = input<string | undefined>(undefined);
  readonly minimal = input(false);
  readonly logout = output<void>();

  constructor(private router: Router) {}

  get renderedBreadcrumbs(): RenderedBreadcrumb[] {
    return renderBreadcrumbs(this.breadcrumbs());
  }

  navigateHome(): void {
    this.router.navigate(['/projekte']);
  }

  navigateTo(route: string[]): void {
    this.router.navigate(route);
  }
}
