import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-data-table-shell',
  standalone: true,
  template: `
    @if (loading) {
      <div class="rf-card p-6 text-slate-500">{{ loadingText }}</div>
    } @else {
      <div class="overflow-hidden rounded-3xl bg-white shadow-sm">
        <table class="min-w-full text-sm">
          <ng-content select="[tableHead]" />
          <ng-content select="[tableBody]" />
        </table>
      </div>
    }
  `
})
export class DataTableShell {
  @Input() loading = false;
  @Input() loadingText = 'Cargando datos...';
}
