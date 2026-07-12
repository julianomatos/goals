import { Component, computed, input, output } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';

import { Goal, CategoriaMeta, StatusMeta } from '../../../models/goal.model';
import { UiProgressBarComponent } from '../ui-progress-bar/ui-progress-bar.component';

const CATEGORY_ICONS: Record<CategoriaMeta, string> = {
  [CategoriaMeta.VIAGEM]: '✈️',
  [CategoriaMeta.RESERVA_EMERGENCIA]: '🛡️',
  [CategoriaMeta.COMPRA]: '🛒',
  [CategoriaMeta.INVESTIMENTO]: '📈',
  [CategoriaMeta.OUTRO]: '🎯',
};

const CATEGORY_LABELS: Record<CategoriaMeta, string> = {
  [CategoriaMeta.VIAGEM]: 'Viagem',
  [CategoriaMeta.RESERVA_EMERGENCIA]: 'Reserva de Emergência',
  [CategoriaMeta.COMPRA]: 'Compra',
  [CategoriaMeta.INVESTIMENTO]: 'Investimento',
  [CategoriaMeta.OUTRO]: 'Outro',
};

const STATUS_LABELS: Record<StatusMeta, string> = {
  [StatusMeta.EM_ANDAMENTO]: 'Em Andamento',
  [StatusMeta.CONCLUIDA]: 'Concluída',
  [StatusMeta.ATRASADA]: 'Atrasada',
};

@Component({
  selector: 'goal-card',
  standalone: true,
  imports: [CurrencyPipe, DatePipe, RouterLink, UiProgressBarComponent],
  templateUrl: './goal-card.component.html',
  styleUrl: './goal-card.component.scss',
})
export class GoalCardComponent {
  goal = input.required<Goal>();

  deleteClicked = output<number>();

  protected readonly icon        = computed(() => CATEGORY_ICONS[this.goal().categoria]);
  protected readonly categoryLabel = computed(() => CATEGORY_LABELS[this.goal().categoria]);
  protected readonly statusLabel = computed(() => STATUS_LABELS[this.goal().status]);

  protected readonly statusClass = computed(() => {
    switch (this.goal().status) {
      case StatusMeta.CONCLUIDA: return 'concluida';
      case StatusMeta.ATRASADA:  return 'atrasada';
      default:                   return 'em-andamento';
    }
  });
}
