import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ActivatedRoute } from '@angular/router';
import { ConfirmationService, MessageService } from 'primeng/api';

import { ObjetoDetail } from './objeto-detail';
import { ObjetoFacade } from '../../../facade/objeto.facade';

describe('ObjetoDetail', () => {
  it('should create', async () => {
    await TestBed.configureTestingModule({
      imports: [ObjetoDetail],
      providers: [
        { provide: ObjetoFacade, useValue: { getById: () => of({ id: 1, titulo: 'Objeto', tipo: 'PERDIDO', estado: 'REGISTRADO' }), delete: () => of(void 0) } },
        { provide: ActivatedRoute, useValue: { snapshot: { paramMap: { get: () => '1' } } } },
        MessageService,
        ConfirmationService
      ]
    }).compileComponents();
    const fixture = TestBed.createComponent(ObjetoDetail);
    expect(fixture.componentInstance).toBeTruthy();
  });
});
