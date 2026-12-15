import { MessageService } from 'primeng/api';

import { KeycloakService } from '../services/keycloak.service';

/**
 * Inicia el flujo de autenticación de Keycloak desde un guard.
 *
 * La redirección al proveedor descarga la SPA, por eso el guard devuelve `false`
 * mientras el navegador abandona la página. Si el redirect no se puede iniciar,
 * se avisa al usuario y la navegación queda bloqueada.
 */
export function iniciarSesionKeycloak(keycloakService: KeycloakService, messageService: MessageService): void {
  keycloakService.login(window.location.href).catch(() => {
    messageService.add({
      severity: 'error',
      summary: 'Autenticación',
      detail: 'No se pudo iniciar sesión. Vuelva a intentarlo.'
    });
  });
}
