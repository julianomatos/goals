import { Component, computed, input } from '@angular/core';
import { StatusMeta } from '../../../models/goal.model';

@Component({
  selector: 'ui-progress-bar',
  standalone: true,
  templateUrl: './ui-progress-bar.component.html',
  styleUrl: './ui-progress-bar.component.scss',
})
export class UiProgressBarComponent {
  value  = input.required<number>();
  status = input.required<StatusMeta>();

  protected readonly clamped = computed(() =>
    Math.round(Math.min(100, Math.max(0, this.value())))
  );

  protected readonly statusClass = computed(() => {
    switch (this.status()) {
      case StatusMeta.CONCLUIDA:   return 'concluida';
      case StatusMeta.ATRASADA:    return 'atrasada';
      default:                     return 'em-andamento';
    }
  });
}
