import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'goals',
    pathMatch: 'full',
  },
  {
    path: 'goals',
    loadComponent: () =>
      import('./components/goal-list/goal-list.component').then(
        (m) => m.GoalListComponent,
      ),
  },
  {
    path: 'goals/new',
    loadComponent: () =>
      import('./components/goal-form/goal-form.component').then(
        (m) => m.GoalFormComponent,
      ),
  },
  {
    path: 'goals/:id/edit',
    loadComponent: () =>
      import('./components/goal-form/goal-form.component').then(
        (m) => m.GoalFormComponent,
      ),
  },
  {
    path: 'goals/:id',
    loadComponent: () =>
      import('./components/goal-detail/goal-detail.component').then(
        (m) => m.GoalDetailComponent,
      ),
  },
];
