import { Observable } from 'rxjs';
import { MessageService } from 'primeng/api';

export interface AccionConMensaje<T> {
  observable: Observable<T>;
  messageService: MessageService;
  successSummary: string;
  successDetail: string;
  errorDetail: string;
  reload?: () => void;
}

export function ejecutarAccionEstado<T>({
  observable,
  messageService,
  successSummary,
  successDetail,
  errorDetail,
  reload
}: AccionConMensaje<T>): void {
  observable.subscribe({
    next: () => {
      messageService.add({
        severity: 'success',
        summary: successSummary,
        detail: successDetail
      });
      reload?.();
    },
    error: () => messageService.add({
      severity: 'error',
      summary: 'Error',
      detail: errorDetail
    })
  });
}
