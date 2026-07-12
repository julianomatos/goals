import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Observable, Subject, of } from 'rxjs';
import { switchMap, startWith, catchError, map } from 'rxjs/operators';
import { toSignal } from '@angular/core/rxjs-interop';

import { GoalService } from '../../services/goal.service';
import { ToastService } from '../../services/toast.service';
import { Goal, CategoriaMeta, StatusMeta } from '../../models/goal.model';
import { GoalCardComponent } from '../../shared/components/goal-card/goal-card.component';
import { UiSkeletonComponent } from '../../shared/components/ui-skeleton/ui-skeleton.component';

interface GoalListState {
  goals: Goal[];
  loading: boolean;
  error: boolean;
}

@Component({
  selector: 'app-goal-list',
  standalone: true,
  imports: [RouterLink, GoalCardComponent, UiSkeletonComponent],
  templateUrl: './goal-list.component.html',
  styleUrl: './goal-list.component.scss',
})
export class GoalListComponent {
  private readonly goalService  = inject(GoalService);
  private readonly toastService = inject(ToastService);

  // Retry trigger
  private readonly reload$ = new Subject<void>();

  // State stream: startWith loading, then data or error
  private readonly state = toSignal(
    this.reload$.pipe(
      startWith(undefined),
      switchMap(() =>
        this.goalService.getAll().pipe(
          map((goals): GoalListState => ({ goals, loading: false, error: false })),
          startWith<GoalListState>({ goals: [], loading: true, error: false }),
          catchError((): Observable<GoalListState> =>
            of({ goals: [], loading: false, error: true })
          ),
        ),
      ),
    ),
    { initialValue: { goals: [], loading: true, error: false } as GoalListState },
  );

  // Filters
  protected readonly categoryFilter = signal<CategoriaMeta | 'ALL'>('ALL');
  protected readonly statusFilter   = signal<StatusMeta | 'ALL'>('ALL');

  // Derived state
  protected readonly loading = computed(() => this.state().loading);
  protected readonly error   = computed(() => this.state().error);

  protected readonly filteredGoals = computed(() => {
    let goals = this.state().goals;
    if (this.categoryFilter() !== 'ALL') {
      goals = goals.filter((g) => g.categoria === this.categoryFilter());
    }
    if (this.statusFilter() !== 'ALL') {
      goals = goals.filter((g) => g.status === this.statusFilter());
    }
    return goals;
  });

  protected readonly skeletons = [1, 2, 3, 4, 5, 6];

  // Enums available in template
  protected readonly CategoriaMeta = CategoriaMeta;
  protected readonly StatusMeta    = StatusMeta;

  retry(): void {
    this.reload$.next();
  }

  onDelete(id: number): void {
    if (!confirm('Tem certeza que deseja excluir esta meta?')) return;

    this.goalService.delete(id).subscribe({
      next: () => {
        this.toastService.success('Meta excluída com sucesso!');
        this.reload$.next();
      },
    });
  }
}
