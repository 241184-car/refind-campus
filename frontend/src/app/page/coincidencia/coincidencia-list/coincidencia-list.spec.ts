import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ConfirmationService, MessageService } from 'primeng/api';

import { CoincidenciaList } from './coincidencia-list';
import { CoincidenciaFacade } from '../../../facade/coincidencia.facade';
import { ObjetoFacade } from '../../../facade/objeto.facade';

describe('CoincidenciaList', () => {
  it('should create', async () => {
    await TestBed.configureTestingModule({
      imports: [CoincidenciaList],
      providers: [
        { provide: CoincidenciaFacade, useValue: { getAll: () => of([]), create: () => of({}), updateEstado: () => of({}), delete: () => of(void 0) } },
        { provide: ObjetoFacade, useValue: { getAll: () => of([]) } },
        MessageService,
        ConfirmationService
      ]
    }).compileComponents();
    const fixture = TestBed.createComponent(CoincidenciaList);
    expect(fixture.componentInstance).toBeTruthy();
  });
});
