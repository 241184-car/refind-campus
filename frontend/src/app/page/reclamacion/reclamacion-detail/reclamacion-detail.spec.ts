import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ActivatedRoute } from '@angular/router';
import { MessageService } from 'primeng/api';

import { ReclamacionDetail } from './reclamacion-detail';
import { ReclamacionFacade } from '../../../facade/reclamacion.facade';

describe('ReclamacionDetail', () => {
  it('should create', async () => {
    await TestBed.configureTestingModule({
      imports: [ReclamacionDetail],
      providers: [
        { provide: ReclamacionFacade, useValue: { getById: () => of({ id: 1, objetoId: 1, usuarioId: 1, mensaje: 'Msg', estado: 'PENDIENTE' }), resolver: () => of({}) } },
        { provide: ActivatedRoute, useValue: { snapshot: { paramMap: { get: () => '1' } } } },
        MessageService
      ]
    }).compileComponents();
    const fixture = TestBed.createComponent(ReclamacionDetail);
    expect(fixture.componentInstance).toBeTruthy();
  });
});
