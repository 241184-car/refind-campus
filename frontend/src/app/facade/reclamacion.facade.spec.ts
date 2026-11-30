import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { ReclamacionFacade } from './reclamacion.facade';
import { ReclamacionService } from '../services/reclamacion.service';

describe('ReclamacionFacade', () => {
  it('should call service methods', () => {
    const serviceMock = {
      getAll: () => of([]),
      getById: () => of({}),
      getByUsuario: () => of([]),
      getByObjeto: () => of([]),
      create: () => of({}),
      resolver: () => of({}),
      delete: () => of(void 0)
    };
    TestBed.configureTestingModule({ providers: [ReclamacionFacade, { provide: ReclamacionService, useValue: serviceMock }] });
    const facade = TestBed.inject(ReclamacionFacade);
    facade.getAll().subscribe();
    facade.getById(1).subscribe();
    facade.getByUsuario(1).subscribe();
    facade.getByObjeto(1).subscribe();
    facade.create({ objetoId: 1, usuarioId: 1, mensaje: 'M' }).subscribe();
    facade.resolver(1, { estado: 'APROBADA' }).subscribe();
    facade.delete(1).subscribe();
    expect(facade).toBeTruthy();
  });
});
