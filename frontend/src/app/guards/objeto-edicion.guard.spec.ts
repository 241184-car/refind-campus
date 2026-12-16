import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, convertToParamMap, Router, RouterStateSnapshot } from '@angular/router';
import { MessageService } from 'primeng/api';
import { firstValueFrom, Observable, of, throwError } from 'rxjs';
import type { Mock } from 'vitest';

import { ObjetoFacade } from '../facade/objeto.facade';
import { Objeto } from '../models/objeto.model';
import { KeycloakService } from '../services/keycloak.service';
import { ObjetoPermisosService } from '../services/objeto-permisos.service';
import { objetoEdicionGuard } from './objeto-edicion.guard';

const objeto: Objeto = {
  id: 1,
  titulo: 'Mochila azul',
  descripcion: 'Mochila con cuadernos',
  tipo: 'PERDIDO',
  categoriaId: 1,
  usuarioId: 7,
  fechaEvento: '2026-01-01T10:00:00',
  lugar: 'Aula 101',
  estado: 'REGISTRADO'
};

const ruta = { paramMap: convertToParamMap({ id: '1' }) } as ActivatedRouteSnapshot;
const estado = {} as RouterStateSnapshot;

describe('objetoEdicionGuard', () => {
  let keycloak: {
    isAuthenticated: Mock<() => boolean>;
    login: Mock<(redirectUri?: string) => Promise<void>>;
  };
  let objetoFacade: { getById: Mock<(id: number) => Observable<Objeto>> };
  let permisos: { puedeGestionar: Mock<(usuarioId: number) => Observable<boolean>> };
  let router: { createUrlTree: Mock<(commands: unknown[]) => unknown> };
  let messageService: { add: Mock<(mensaje: unknown) => void> };

  function configurar(opciones: {
    autenticado: boolean;
    permitido: boolean;
    objeto?: Objeto;
    error?: unknown;
  }): void {
    keycloak = {
      isAuthenticated: vi.fn(() => opciones.autenticado),
      login: vi.fn(() => Promise.resolve())
    };
    objetoFacade = {
      getById: vi.fn(() =>
        opciones.error ? throwError(() => opciones.error) : of(opciones.objeto ?? objeto)
      )
    };
    permisos = {
      puedeGestionar: vi.fn(() => of(opciones.permitido))
    };
    router = {
      createUrlTree: vi.fn((commands: unknown[]) => ({ commands }))
    };
    messageService = {
      add: vi.fn()
    };

    TestBed.configureTestingModule({
      providers: [
        { provide: KeycloakService, useValue: keycloak },
        { provide: ObjetoFacade, useValue: objetoFacade },
        { provide: ObjetoPermisosService, useValue: permisos },
        { provide: Router, useValue: router },
        { provide: MessageService, useValue: messageService }
      ]
    });
  }

  async function ejecutar(): Promise<unknown> {
    const resultado = TestBed.runInInjectionContext(() => objetoEdicionGuard(ruta, estado));
    return resultado instanceof Observable ? firstValueFrom(resultado) : resultado;
  }

  it('permite la edicion al propietario', async () => {
    configurar({ autenticado: true, permitido: true });

    await expect(ejecutar()).resolves.toBe(true);
    expect(objetoFacade.getById).toHaveBeenCalledWith(1);
    expect(permisos.puedeGestionar).toHaveBeenCalledWith(7);
  });

  it('permite la edicion al administrador', async () => {
    configurar({ autenticado: true, permitido: true });

    await expect(ejecutar()).resolves.toBe(true);
  });

  it('redirige al detalle y avisa cuando el usuario no es propietario', async () => {
    configurar({ autenticado: true, permitido: false });

    await expect(ejecutar()).resolves.toEqual({ commands: ['/objetos', 1] });
    expect(messageService.add).toHaveBeenCalledWith(
      expect.objectContaining({ severity: 'error', summary: 'Acceso denegado' })
    );
  });

  it('inicia sesion y bloquea el acceso directo del usuario anonimo', async () => {
    configurar({ autenticado: false, permitido: false });

    await expect(ejecutar()).resolves.toBe(false);
    expect(keycloak.login).toHaveBeenCalledTimes(1);
    expect(objetoFacade.getById).not.toHaveBeenCalled();
  });

  it('redirige al listado cuando el objeto no existe', async () => {
    configurar({
      autenticado: true,
      permitido: false,
      error: new HttpErrorResponse({ status: 404 })
    });

    await expect(ejecutar()).resolves.toEqual({ commands: ['/objetos'] });
    expect(messageService.add).toHaveBeenCalledWith(
      expect.objectContaining({ severity: 'warn', summary: 'No encontrado' })
    );
  });
});
