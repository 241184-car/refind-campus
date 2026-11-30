import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { CategoriaFacade } from './categoria.facade';
import { CategoriaService } from '../services/categoria.service';

describe('CategoriaFacade', () => {
  it('should call service methods', () => {
    const serviceMock = {
      getAll: () => of([]),
      getById: () => of({}),
      create: () => of({}),
      update: () => of({}),
      patch: () => of({}),
      delete: () => of(void 0)
    };
    TestBed.configureTestingModule({ providers: [CategoriaFacade, { provide: CategoriaService, useValue: serviceMock }] });
    const facade = TestBed.inject(CategoriaFacade);
    facade.getAll().subscribe();
    facade.getById(1).subscribe();
    facade.create({ nombre: 'X' }).subscribe();
    facade.update(1, { nombre: 'X', activo: true }).subscribe();
    facade.patch(1, {}).subscribe();
    facade.delete(1).subscribe();
    expect(facade).toBeTruthy();
  });
});
