import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { ToastModule } from 'primeng/toast';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ProgressBarModule } from 'primeng/progressbar';

import { LoadingService } from './services/loading.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, ToastModule, ConfirmDialogModule, ProgressBarModule],
  providers: [],
  template: `
    @if (loadingService.isLoading() > 0) {
      <p-progressbar mode="indeterminate" [style]="{ height: '4px' }"></p-progressbar>
    }
    <p-toast></p-toast>
    <p-confirmdialog></p-confirmdialog>
    <router-outlet></router-outlet>
  `
})
export class App {
  constructor(public loadingService: LoadingService) {}
}
