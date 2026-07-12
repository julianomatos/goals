import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { GoalService } from '../../services/goal.service';
import { ToastService } from '../../services/toast.service';
import { CategoriaMeta, GoalCreateRequest } from '../../models/goal.model';

function futureDateValidator(control: AbstractControl): ValidationErrors | null {
  if (!control.value) return null;
  const input = new Date(control.value + 'T00:00:00');
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  return input >= today ? null : { pastDate: true };
}

@Component({
  selector: 'app-goal-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './goal-form.component.html',
  styleUrl: './goal-form.component.scss',
})
export class GoalFormComponent implements OnInit {
  private readonly fb           = inject(FormBuilder);
  private readonly goalService  = inject(GoalService);
  private readonly toastService = inject(ToastService);
  private readonly router       = inject(Router);
  private readonly route        = inject(ActivatedRoute);
  private readonly destroyRef   = inject(DestroyRef);

  protected readonly isEditMode = signal(false);
  protected readonly loading    = signal(false);
  protected readonly submitted  = signal(false);
  protected readonly CategoriaMeta = CategoriaMeta;
  protected readonly today = new Date().toISOString().split('T')[0];

  private editId: number | null = null;

  protected readonly form = this.fb.group({
    titulo:    ['', [Validators.required, Validators.minLength(3), Validators.maxLength(100)]],
    valorAlvo: [null as number | null, [Validators.required, Validators.min(0.01)]],
    dataAlvo:  ['', [Validators.required, futureDateValidator]],
    categoria: ['' as CategoriaMeta | '', [Validators.required]],
  });

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) return;

    this.isEditMode.set(true);
    this.editId = +id;
    this.loading.set(true);

    this.goalService
      .getById(+id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (goal) => {
          this.form.patchValue({
            titulo: goal.titulo,
            valorAlvo: goal.valorAlvo,
            dataAlvo: goal.dataAlvo,
            categoria: goal.categoria,
          });
          this.loading.set(false);
        },
        error: () => {
          this.loading.set(false);
          this.router.navigate(['/goals']);
        },
      });
  }

  submit(): void {
    this.submitted.set(true);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    const raw = this.form.getRawValue();
    const payload: GoalCreateRequest = {
      titulo:    raw.titulo!,
      valorAlvo: raw.valorAlvo!,
      dataAlvo:  raw.dataAlvo!,
      categoria: raw.categoria as CategoriaMeta,
    };

    const request$ =
      this.isEditMode() && this.editId !== null
        ? this.goalService.update(this.editId, payload)
        : this.goalService.create(payload);

    request$.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.loading.set(false);
        this.toastService.success(
          this.isEditMode() ? 'Meta atualizada com sucesso!' : 'Meta criada com sucesso!',
        );
        this.router.navigate(['/goals']);
      },
      error: () => this.loading.set(false),
    });
  }

  hasError(field: string): boolean {
    const ctrl = this.form.get(field);
    return !!(ctrl?.invalid && (ctrl.touched || this.submitted()));
  }

  getError(field: string): string {
    const errors = this.form.get(field)?.errors;
    if (!errors) return '';
    if (errors['required'])   return 'Este campo é obrigatório.';
    if (errors['minlength'])  return `Mínimo de ${errors['minlength'].requiredLength} caracteres.`;
    if (errors['maxlength'])  return `Máximo de ${errors['maxlength'].requiredLength} caracteres.`;
    if (errors['min'])        return 'O valor deve ser maior que zero.';
    if (errors['pastDate'])   return 'A data alvo deve ser hoje ou no futuro.';
    return 'Campo inválido.';
  }
}
