import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class LoadingService {
  private readonly pendingRequests = signal(0);

  readonly isLoading = this.pendingRequests.asReadonly();

  show(): void {
    this.pendingRequests.update((value) => value + 1);
  }

  hide(): void {
    this.pendingRequests.update((value) => Math.max(0, value - 1));
  }
}
