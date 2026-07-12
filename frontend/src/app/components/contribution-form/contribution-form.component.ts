import { Component, DestroyRef, inject, input, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { ContributionService } from '../../services/contribution.service';
import { ToastService } from '../../services/toast.service';
import { ContributionCreateRequest } from '../../models/contribution.model';

@Component({
  selector: 'app-contribution-form',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './contribution-form.component.html',
  styleUrl: './contribution-form.component.scss',
})
export class ContributionFormComponent {
  private readonly fb                  = inject(FormBuilder);
  private readonly contributionService = inject(ContributionService);
  private readonly toastService        = inject(ToastService);
  private readonly destroyRef          = inject(DestroyRef);

  goalId      = input.required<number>();
  contributed = output<void>();

  protected readonly submitting = signal(false);
  protected readonly submitted  = signal(false);
  protected readonly today = new Date().toISOString().split('T')[0];

  protected readonly form = this.fb.group({
    valor:     [null as number | null, [Validators.required, Validators.min(0.01)]],
    data:      [this.today, [Validators.required]],
    observacao: [''],
  });

  submit(): void {
    this.submitted.set(true);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    const raw = this.form.getRawValue();
    const payload: ContributionCreateRequest = {
      valor: raw.valor!,
      data:  raw.data!,
      ...(raw.observacao ? { observacao: raw.observacao } : {}),
    };

    this.contributionService
      .create(this.goalId(), payload)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.submitting.set(false);
          this.submitted.set(false);
          this.toastService.success('Aporte registrado com sucesso!');
          this.form.reset({ data: this.today });
          this.contributed.emit();
        },
        error: () => this.submitting.set(false),
      });
  }

  hasError(field: string): boolean {
    const ctrl = this.form.get(field);
    return !!(ctrl?.invalid && (ctrl.touched || this.submitted()));
  }

  getError(field: string): string {
    const errors = this.form.get(field)?.errors;
    if (!errors) return '';
    if (errors['required']) return 'Campo obrigatório.';
    if (errors['min'])      return 'Valor deve ser maior que zero.';
    return 'Campo inválido.';
  }
}
