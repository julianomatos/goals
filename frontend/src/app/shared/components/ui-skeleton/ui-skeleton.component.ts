import { Component, input } from '@angular/core';

@Component({
  selector: 'ui-skeleton',
  standalone: true,
  template: '<div class="skeleton" [style.width]="width()" [style.height]="height()" [class.skeleton--circle]="variant() === \'circle\'"></div>',
  styleUrl: './ui-skeleton.component.scss',
})
export class UiSkeletonComponent {
  width   = input<string>('100%');
  height  = input<string>('1rem');
  variant = input<'rect' | 'circle'>('rect');
}
