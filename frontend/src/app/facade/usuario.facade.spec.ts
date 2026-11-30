import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { UsuarioFacade } from './usuario.facade';
import { UsuarioService } from '../services/usuario.service';

describe('UsuarioFacade', () => {
  it('should call service methods', () => {
    const serviceMock = {
      getAll: () => of([]),
      getById: () => of({}),
      getByKeycloakId: () => of({}),
      create: () => of({}),
      updateProfile: () => of({}),
      updateEstado: () => of({}),
      updateRol: () => of({}),
      delete: () => of(void 0)
    };
    TestBed.configureTestingModule({ providers: [UsuarioFacade, { provide: UsuarioService, useValue: serviceMock }] });
    const facade = TestBed.inject(UsuarioFacade);
    facade.getAll().subscribe();
    facade.getById(1).subscribe();
    facade.create({ keycloakId: 'kc', nombre: 'A', apellido: 'B', email: 'a@test.com' }).subscribe();
    facade.updateProfile(1, { nombre: 'A', apellido: 'B', email: 'a@test.com' }).subscribe();
    facade.updateEstado(1, { estado: 'ACTIVO' }).subscribe();
    facade.updateRol(1, { rol: 'ESTUDIANTE' }).subscribe();
    facade.delete(1).subscribe();
    expect(facade).toBeTruthy();
  });
});
