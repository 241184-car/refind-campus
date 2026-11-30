import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ActivatedRoute } from '@angular/router';
import { MessageService } from 'primeng/api';

import { ObjetoForm } from './objeto-form';
import { ObjetoFacade } from '../../../facade/objeto.facade';
import { CategoriaFacade } from '../../../facade/categoria.facade';

describe('ObjetoForm', () => {
  it('should create', async () => {
    await TestBed.configureTestingModule({
      imports: [ObjetoForm],
      providers: [
        { provide: ObjetoFacade, useValue: { getById: () => of({ id: 1, titulo: 'Objeto', descripcion: 'Desc', tipo: 'PERDIDO', categoriaId: 1, usuarioId: 1, fechaEvento: '2026-01-01T10:00:00', lugar: 'Aula', estado: 'REGISTRADO' }), create: () => of({}), update: () => of({}) } },
        { provide: CategoriaFacade, useValue: { getAll: () => of([]) } },
        { provide: ActivatedRoute, useValue: { snapshot: { paramMap: { get: () => null } } } },
        MessageService
      ]
    }).compileComponents();
    const fixture = TestBed.createComponent(ObjetoForm);
    expect(fixture.componentInstance).toBeTruthy();
  });
});
