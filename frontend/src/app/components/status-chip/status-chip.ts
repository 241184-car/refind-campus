import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-status-chip',
  standalone: true,
  template: `<span class="rf-chip" [class]="chipClass">{{ estado }}</span>`
})
export class StatusChip {
  @Input() estado = '';

  get chipClass(): string {
    if (this.estado === 'CONFIRMADA' || this.estado === 'APROBADA') {
      return 'bg-emerald-100 text-emerald-700';
    }
    if (this.estado === 'RECHAZADA') {
      return 'bg-red-100 text-red-700';
    }
    return 'bg-amber-100 text-amber-700';
  }
}
