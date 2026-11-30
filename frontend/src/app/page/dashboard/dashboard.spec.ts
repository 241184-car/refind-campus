import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';

import { ObjetoFacade } from '../../facade/objeto.facade';
import { CategoriaFacade } from '../../facade/categoria.facade';
import { CoincidenciaFacade } from '../../facade/coincidencia.facade';
import { ReclamacionFacade } from '../../facade/reclamacion.facade';

import { Dashboard } from './dashboard';

describe('Dashboard', () => {
  it('should create', async () => {
    await TestBed.configureTestingModule({
      imports: [Dashboard],
      providers: [
        provideRouter([]),
        { provide: ObjetoFacade, useValue: { getAll: () => of([]) } },
        { provide: CategoriaFacade, useValue: { getAll: () => of([]) } },
        { provide: CoincidenciaFacade, useValue: { getAll: () => of([]) } },
        { provide: ReclamacionFacade, useValue: { getAll: () => of([]) } }
      ]
    }).compileComponents();
    const fixture = TestBed.createComponent(Dashboard);
    expect(fixture.componentInstance).toBeTruthy();
  });
});
