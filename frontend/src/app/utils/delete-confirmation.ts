import { ConfirmationService } from 'primeng/api';

export function confirmarEliminacion(
  confirmationService: ConfirmationService,
  message: string,
  accept: () => void
): void {
  confirmationService.confirm({
    message,
    header: 'Confirmación',
    icon: 'pi pi-exclamation-triangle',
    accept
  });
}
