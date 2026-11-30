import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { CoincidenciaFacade } from './coincidencia.facade';
import { CoincidenciaService } from '../services/coincidencia.service';

describe('CoincidenciaFacade', () => {
  it('should call service methods', () => {
    const serviceMock = {
      getAll: () => of([]),
      getById: () => of({}),
      create: () => of({}),
      update: () => of({}),
      updateEstado: () => of({}),
      delete: () => of(void 0)
    };
    TestBed.configureTestingModule({ providers: [CoincidenciaFacade, { provide: CoincidenciaService, useValue: serviceMock }] });
    const facade = TestBed.inject(CoincidenciaFacade);
    facade.getAll().subscribe();
    facade.getById(1).subscribe();
    facade.create({ objetoPerdidoId: 1, objetoEncontradoId: 2 }).subscribe();
    facade.update(1, { estado: 'CONFIRMADA' }).subscribe();
    facade.updateEstado(1, { estado: 'CONFIRMADA' }).subscribe();
    facade.delete(1).subscribe();
    expect(facade).toBeTruthy();
  });
});
