import { TestBed } from '@angular/core/testing';
import { firstValueFrom, Observable, of, throwError } from 'rxjs';
import type { Mock } from 'vitest';

import { UsuarioFacade } from '../facade/usuario.facade';
import { Usuario } from '../models/usuario.model';
import { KeycloakService } from '../security/keycloak.service';
import { ObjetoPermisosService } from './objeto-permisos.service';

const usuario = (id: number): Usuario => ({
  id,
  keycloakId: `keycloak-${id}`,
  nombre: 'Nombre',
  apellido: 'Apellido',
  email: `usuario${id}@refindcampus.com`,
  rol: 'ESTUDIANTE',
  estado: 'ACTIVO'
});

describe('ObjetoPermisosService', () => {
  let servicio: ObjetoPermisosService;
  let keycloak: {
    isAuthenticated: Mock<() => boolean>;
    hasRole: Mock<(rol: string) => boolean>;
  };
  let usuarioFacade: { getMe: Mock<() => Observable<Usuario>> };

  function configurar(autenticado: boolean, admin: boolean, idUsuarioActual = 1): void {
    keycloak = {
      isAuthenticated: vi.fn(() => autenticado),
      hasRole: vi.fn((rol: string) => admin && rol === 'ADMIN')
    };
    usuarioFacade = {
      getMe: vi.fn(() => of(usuario(idUsuarioActual)))
    };

    TestBed.configureTestingModule({
      providers: [
        { provide: KeycloakService, useValue: keycloak },
        { provide: UsuarioFacade, useValue: usuarioFacade }
      ]
    });

    servicio = TestBed.inject(ObjetoPermisosService);
  }

  it('permite gestionar al propietario del objeto', async () => {
    configurar(true, false, 7);

    const permitido = await firstValueFrom(servicio.puedeGestionar(7));

    expect(permitido).toBe(true);
    expect(usuarioFacade.getMe).toHaveBeenCalledTimes(1);
  });

  it('deniega la gestion a otro estudiante autenticado', async () => {
    configurar(true, false, 8);

    const permitido = await firstValueFrom(servicio.puedeGestionar(7));

    expect(permitido).toBe(false);
    expect(usuarioFacade.getMe).toHaveBeenCalledTimes(1);
  });

  it('permite gestionar al administrador sin consultar el perfil local', async () => {
    configurar(true, true, 99);

    const permitido = await firstValueFrom(servicio.puedeGestionar(7));

    expect(permitido).toBe(true);
    expect(usuarioFacade.getMe).not.toHaveBeenCalled();
  });

  it('deniega la gestion al usuario anonimo', async () => {
    configurar(false, false);

    const permitido = await firstValueFrom(servicio.puedeGestionar(7));

    expect(permitido).toBe(false);
    expect(usuarioFacade.getMe).not.toHaveBeenCalled();
  });

  it('deniega la gestion si no se puede resolver el perfil local', async () => {
    configurar(true, false);
    usuarioFacade.getMe.mockReturnValue(throwError(() => new Error('sin sesion valida')));

    const permitido = await firstValueFrom(servicio.puedeGestionar(7));

    expect(permitido).toBe(false);
  });

  it('oculta la gestion en listados para un usuario anonimo', () => {
    configurar(false, false);

    expect(servicio.puedeGestionarCon(7, null)).toBe(false);
  });

  it('no consulta el perfil local de un usuario anonimo', async () => {
    configurar(false, false);

    await expect(firstValueFrom(servicio.getUsuarioActual())).resolves.toBeNull();
    expect(usuarioFacade.getMe).not.toHaveBeenCalled();
  });

  it('expone el usuario local cuando hay sesion autenticada', async () => {
    configurar(true, false, 12);

    await expect(firstValueFrom(servicio.getUsuarioActual())).resolves.toMatchObject({ id: 12 });
    expect(usuarioFacade.getMe).toHaveBeenCalledTimes(1);
  });
});
