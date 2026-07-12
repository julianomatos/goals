import { Component, computed, inject } from '@angular/core';
import { CurrencyPipe, DatePipe, DecimalPipe } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Observable, Subject, forkJoin, of } from 'rxjs';
import { catchError, map, startWith, switchMap } from 'rxjs/operators';
import { toSignal } from '@angular/core/rxjs-interop';

import { GoalService } from '../../services/goal.service';
import { ContributionService } from '../../services/contribution.service';
import { ToastService } from '../../services/toast.service';
import { Goal, StatusMeta } from '../../models/goal.model';
import { Contribution } from '../../models/contribution.model';
import { Projection } from '../../models/projection.model';
import { UiProgressBarComponent } from '../../shared/components/ui-progress-bar/ui-progress-bar.component';
import { UiSkeletonComponent } from '../../shared/components/ui-skeleton/ui-skeleton.component';
import { ContributionFormComponent } from '../contribution-form/contribution-form.component';

interface DetailState {
  goal: Goal | null;
  contributions: Contribution[];
  projection: Projection | null;
  loading: boolean;
  error: boolean;
}

const INITIAL_STATE: DetailState = {
  goal: null, contributions: [], projection: null, loading: true, error: false,
};

@Component({
  selector: 'app-goal-detail',
  standalone: true,
  imports: [
    CurrencyPipe, DatePipe, DecimalPipe, RouterLink,
    UiProgressBarComponent, UiSkeletonComponent, ContributionFormComponent,
  ],
  templateUrl: './goal-detail.component.html',
  styleUrl: './goal-detail.component.scss',
})
export class GoalDetailComponent {
  private readonly goalService         = inject(GoalService);
  private readonly contributionService = inject(ContributionService);
  private readonly toastService        = inject(ToastService);
  private readonly router              = inject(Router);
  private readonly route               = inject(ActivatedRoute);

  private readonly goalId = +(this.route.snapshot.paramMap.get('id') ?? '0');
  private readonly reload$ = new Subject<void>();

  private readonly state = toSignal(
    this.reload$.pipe(
      startWith(undefined),
      switchMap(() =>
        forkJoin({
          goal:          this.goalService.getById(this.goalId),
          contributions: this.contributionService.getByGoalId(this.goalId),
          projection:    this.contributionService.getProjection(this.goalId),
        }).pipe(
          map((data): DetailState => ({ ...data, loading: false, error: false })),
          startWith<DetailState>({ ...INITIAL_STATE }),
          catchError((): Observable<DetailState> =>
            of({ ...INITIAL_STATE, loading: false, error: true }),
          ),
        ),
      ),
    ),
    { initialValue: { ...INITIAL_STATE } },
  );

  protected readonly loading      = computed(() => this.state().loading);
  protected readonly error        = computed(() => this.state().error);
  protected readonly goal         = computed(() => this.state().goal);
  protected readonly contributions = computed(() => this.state().contributions);
  protected readonly projection   = computed(() => this.state().projection);

  protected readonly StatusMeta = StatusMeta;

  reload(): void { this.reload$.next(); }

  onDelete(): void {
    if (!this.goal() || !confirm(`Excluir a meta "${this.goal()!.titulo}"?`)) return;

    this.goalService.delete(this.goalId).subscribe({
      next: () => {
        this.toastService.success('Meta excluída.');
        this.router.navigate(['/goals']);
      },
    });
  }
}
