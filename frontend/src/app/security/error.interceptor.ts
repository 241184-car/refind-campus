import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';

import { MessageService } from 'primeng/api';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const messageService = inject(MessageService);

  return next(req).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse) {
        if (error.status === 401) {
          messageService.add({
            severity: 'warn',
            summary: 'No autorizado',
            detail: 'La API rechazó la autenticación. Si estás realizando una acción protegida, vuelve a iniciar sesión.'
          });
        } else if (error.status === 403) {
          messageService.add({
            severity: 'error',
            summary: 'Acceso denegado',
            detail: 'No tiene permisos para realizar esta operacion.'
          });
        } else if (error.status === 0) {
          messageService.add({
            severity: 'error',
            summary: 'Sin conexion',
            detail: 'No se pudo conectar con el backend.'
          });
        } else {
          const detail = (error.error && typeof error.error === 'object' && 'message' in error.error)
            ? String(error.error.message)
            : 'Ocurrio un error inesperado.';
          messageService.add({
            severity: 'error',
            summary: `Error ${error.status}`,
            detail
          });
        }
      }
      return throwError(() => error);
    })
  );
};
