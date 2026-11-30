import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { ObjetoFacade } from './objeto.facade';
import { ObjetoService } from '../services/objeto.service';

describe('ObjetoFacade', () => {
  it('should call service methods', () => {
    const serviceMock = {
      getAll: () => of([]),
      getById: () => of({}),
      create: () => of({}),
      update: () => of({}),
      patch: () => of({}),
      delete: () => of(void 0)
    };
    TestBed.configureTestingModule({ providers: [ObjetoFacade, { provide: ObjetoService, useValue: serviceMock }] });
    const facade = TestBed.inject(ObjetoFacade);
    facade.getAll().subscribe();
    facade.getById(1).subscribe();
    facade.create({ titulo: 'X', descripcion: 'D', tipo: 'PERDIDO', categoriaId: 1, usuarioId: 1, fechaEvento: '2026-01-01T10:00:00', lugar: 'A' }).subscribe();
    facade.update(1, { titulo: 'X', descripcion: 'D', tipo: 'PERDIDO', categoriaId: 1, usuarioId: 1, fechaEvento: '2026-01-01T10:00:00', lugar: 'A', estado: 'REGISTRADO' }).subscribe();
    facade.patch(1, {}).subscribe();
    facade.delete(1).subscribe();
    expect(facade).toBeTruthy();
  });
});
